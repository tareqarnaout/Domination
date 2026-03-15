package net.yura.ios;

import com.android.org.bouncycastle.asn1.ASN1Encodable;
import com.android.org.bouncycastle.asn1.ASN1InputStream;
import com.android.org.bouncycastle.asn1.ASN1Object;
import com.android.org.bouncycastle.asn1.ASN1ObjectIdentifier;
import com.android.org.bouncycastle.asn1.ASN1OctetString;
import com.android.org.bouncycastle.asn1.ASN1Primitive;
import com.android.org.bouncycastle.asn1.ASN1Sequence;
import com.android.org.bouncycastle.asn1.ASN1TaggedObject;
import com.android.org.bouncycastle.asn1.DERSet;
import com.android.org.bouncycastle.asn1.DERTaggedObject;
import org.moe.natj.general.ptr.impl.PtrFactory;
import java.io.FileInputStream;
import java.io.IOException;
import apple.foundation.NSBundle;
import apple.foundation.NSData;
import apple.foundation.NSDictionary;
import apple.foundation.NSPropertyListSerialization;
import apple.foundation.enums.NSPropertyListFormat;
import apple.foundation.enums.NSPropertyListMutabilityOptions;

public class iOSProvisioning {

    public static String getApsEnvironment() {
        try {
            byte[] plist = getEmbeddedMobileprovisionPListData();
            if (plist != null) {
                return getApsEnvironment(plist);
            }
        }
        catch (Throwable ex) {
            ex.printStackTrace();
        }
        return null;
    }

    public static String getApsEnvironment(byte[] bytes) {
        NSData data = iOSUtil.toNSData(bytes, 0, bytes.length);
        NSDictionary root = (NSDictionary)NSPropertyListSerialization.propertyListWithDataOptionsFormatError(data, NSPropertyListMutabilityOptions.Immutable, PtrFactory.newNUIntReference(NSPropertyListFormat.XMLFormat_v1_0), null);
        NSDictionary entitlements = (NSDictionary)root.get("Entitlements");
        return (String)entitlements.get("aps-environment");
    }

    public static byte[] getEmbeddedMobileprovisionPListData() throws IOException {
        String mobileprovision = iOSUtil.MAIN_BUNDLE.pathForResourceOfType("embedded", "mobileprovision");

        if (mobileprovision != null) {
            ASN1InputStream in = new ASN1InputStream(new FileInputStream(mobileprovision));
            try {
                ASN1Primitive obj = in.readObject();

                ASN1Object taggedObject = findAsn1Value("1.2.840.113549.1.7.1", obj);
                if (taggedObject instanceof ASN1TaggedObject) {
                    ASN1Primitive octetString = ((ASN1TaggedObject) taggedObject).getObject();
                    if (octetString instanceof ASN1OctetString) {
                        return ((ASN1OctetString) octetString).getOctets();
                    }
                }
            }
            finally {
                in.close();
            }
        }
        return null;
    }

    public static ASN1Object findAsn1Value(String id, ASN1Encodable obj) {
        ASN1Object result;
        if (obj instanceof ASN1Sequence) {
            boolean foundOID = false;
            ASN1Sequence sequence = (ASN1Sequence)obj;
            for (int c = 0; c < sequence.size(); c++) {
                ASN1Encodable entry = sequence.getObjectAt(c);

                if (entry instanceof ASN1ObjectIdentifier && id.equals(((ASN1ObjectIdentifier)entry).getId())) {
                    foundOID = true;
                }
                else if (foundOID) {
                    return (ASN1Object)entry;
                }
                else {
                    result = findAsn1Value(id, entry);
                    if (result != null) {
                        return result;
                    }
                }
            }
        }
        else if (obj instanceof DERTaggedObject) {
            result = findAsn1Value(id, ((DERTaggedObject)obj).getObject());
            if (result != null) {
                return result;
            }
        }
        else if (obj instanceof DERSet) {
            DERSet set = (DERSet)obj;
            for (int c = 0; c < set.size(); c++) {
                ASN1Encodable entry = set.getObjectAt(c);
                result = findAsn1Value(id, entry);
                if (result != null) {
                    return result;
                }
            }
        }
        return null;
    }
}
