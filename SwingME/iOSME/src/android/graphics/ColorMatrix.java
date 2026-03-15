package android.graphics;

import java.util.Arrays;
import apple.coreimage.CIFilter;
import apple.coreimage.CIVector;

/**
 * class "borrowed" from AOSP
 */
public class ColorMatrix {
    private final float[] mArray = new float[20];

    public ColorMatrix() {
        this.reset();
    }

    public ColorMatrix(float[] src) {
        System.arraycopy(src, 0, this.mArray, 0, 20);
    }

    public ColorMatrix(ColorMatrix src) {
        System.arraycopy(src.mArray, 0, this.mArray, 0, 20);
    }

    public final float[] getArray() {
        return this.mArray;
    }

    public void reset() {
        final float[] a = mArray;
        Arrays.fill(a, 0);
        a[0] = a[6] = a[12] = a[18] = 1;
    }

    public void set(ColorMatrix src) {
        System.arraycopy(src.mArray, 0, this.mArray, 0, 20);
    }

    public void set(float[] src) {
        System.arraycopy(src, 0, this.mArray, 0, 20);
    }

    public void setScale(float rScale, float gScale, float bScale, float aScale) {
        float[] a = this.mArray;

        for(int i = 19; i > 0; --i) {
            a[i] = 0.0F;
        }

        a[0] = rScale;
        a[6] = gScale;
        a[12] = bScale;
        a[18] = aScale;
    }

    public void setRotate(int axis, float degrees) {
        this.reset();
        float radians = degrees * 3.1415927F / 180.0F;
        float cosine = (float)Math.cos((double)radians);
        float sine = (float)Math.sin((double)radians);
        switch(axis) {
            case 0:
                this.mArray[6] = this.mArray[12] = cosine;
                this.mArray[7] = sine;
                this.mArray[11] = -sine;
                break;
            case 1:
                this.mArray[0] = this.mArray[17] = cosine;
                this.mArray[2] = sine;
                this.mArray[15] = -sine;
                break;
            case 2:
                this.mArray[0] = this.mArray[6] = cosine;
                this.mArray[1] = sine;
                this.mArray[5] = -sine;
                break;
            default:
                throw new RuntimeException();
        }

    }

    public void setConcat(ColorMatrix matA, ColorMatrix matB) {
        Object tmp = null;
        float[] var9;
        if(matA != this && matB != this) {
            var9 = this.mArray;
        } else {
            var9 = new float[20];
        }

        float[] a = matA.mArray;
        float[] b = matB.mArray;
        int index = 0;

        for(int j = 0; j < 20; j += 5) {
            for(int i = 0; i < 4; ++i) {
                var9[index++] = a[j + 0] * b[i + 0] + a[j + 1] * b[i + 5] + a[j + 2] * b[i + 10] + a[j + 3] * b[i + 15];
            }

            var9[index++] = a[j + 0] * b[4] + a[j + 1] * b[9] + a[j + 2] * b[14] + a[j + 3] * b[19] + a[j + 4];
        }

        if(var9 != this.mArray) {
            System.arraycopy(var9, 0, this.mArray, 0, 20);
        }

    }

    public void preConcat(ColorMatrix prematrix) {
        this.setConcat(this, prematrix);
    }

    public void postConcat(ColorMatrix postmatrix) {
        this.setConcat(postmatrix, this);
    }

    public void setSaturation(float sat) {
        this.reset();
        float[] m = this.mArray;
        float invSat = 1.0F - sat;
        float R = 0.213F * invSat;
        float G = 0.715F * invSat;
        float B = 0.072F * invSat;
        m[0] = R + sat;
        m[1] = G;
        m[2] = B;
        m[5] = R;
        m[6] = G + sat;
        m[7] = B;
        m[10] = R;
        m[11] = G;
        m[12] = B + sat;
    }

    public void setRGB2YUV() {
        this.reset();
        float[] m = this.mArray;
        m[0] = 0.299F;
        m[1] = 0.587F;
        m[2] = 0.114F;
        m[5] = -0.16874F;
        m[6] = -0.33126F;
        m[7] = 0.5F;
        m[10] = 0.5F;
        m[11] = -0.41869F;
        m[12] = -0.08131F;
    }

    public void setYUV2RGB() {
        this.reset();
        float[] m = this.mArray;
        m[2] = 1.402F;
        m[5] = 1.0F;
        m[6] = -0.34414F;
        m[7] = -0.71414F;
        m[10] = 1.0F;
        m[11] = 1.772F;
        m[12] = 0.0F;
    }

    @Override
    public boolean equals(Object obj) {
        // if (obj == this) return true; -- NaN value would mean matrix != itself
        if (!(obj instanceof ColorMatrix)) {
            return false;
        }

        // we don't use Arrays.equals(), since that considers NaN == NaN
        final float[] other = ((ColorMatrix) obj).mArray;
        for (int i = 0; i < 20; i++) {
            if (other[i] != mArray[i]) {
                return false;
            }
        }
        return true;
    }

    /**
     * convert android ColorMatrix into iOS CIColorMatrix
     */
    public CIFilter toCIFilter() {

        CIFilter filter = CIFilter.filterWithName("CIColorMatrix");
        CIVector rVector = CIVector.vectorWithXYZW(mArray[0], mArray[1], mArray[2], mArray[3]);
        CIVector gVector = CIVector.vectorWithXYZW(mArray[5], mArray[6], mArray[7], mArray[8]);
        CIVector bVector = CIVector.vectorWithXYZW(mArray[10], mArray[11], mArray[12], mArray[13]);
        CIVector aVector = CIVector.vectorWithXYZW(mArray[15], mArray[16], mArray[17], mArray[18]);
        CIVector inputBiasVector = CIVector.vectorWithXYZW(mArray[4] / 255, mArray[9] / 255, mArray[14] / 255, mArray[19] / 255);

        filter.setValueForKey(rVector, "inputRVector");
        filter.setValueForKey(gVector, "inputGVector");
        filter.setValueForKey(bVector, "inputBVector");
        filter.setValueForKey(aVector, "inputAVector");
        filter.setValueForKey(inputBiasVector, "inputBiasVector");

        return filter;
    }
}
