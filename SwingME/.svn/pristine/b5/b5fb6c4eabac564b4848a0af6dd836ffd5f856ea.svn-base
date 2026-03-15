package net.yura.android.plaf;

import javax.microedition.lcdui.Graphics;
import javax.microedition.lcdui.game.Sprite;
import android.graphics.drawable.Animatable;
import android.graphics.drawable.AnimationDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.RotateDrawable;

public class AndroidSprite extends Sprite implements Drawable.Callback {

    Drawable spin;
    Runnable runnable;
    int frame;

    public AndroidSprite(Drawable d, int w, int h) {
        super(w > 1 ? w : d.getIntrinsicWidth(), h > 1 ? h : d.getIntrinsicHeight());
        spin = d;

        if (spin instanceof Animatable) {
            // we call this to get the runnable through the Drawable.Callback interface methods
            spin.setCallback(this);
            ((Animatable) spin).start();
            ((Animatable) spin).stop();
        }
        if (spin instanceof Runnable) {
            runnable = (Runnable)spin;
        }
    }

    // this is called by run
    @Override
    public void invalidateDrawable(Drawable who) {
    }

    // this is called by nextframe (that is called by start AND run)
    @Override
    public void scheduleDrawable(Drawable who, Runnable what, long when) {
        runnable = what;
    }

    // this is called by stop AND run
    @Override
    public void unscheduleDrawable(Drawable who, Runnable what) {
    }

    @Override
    public void paint(Graphics g) {
        Drawable draw;

        if (spin instanceof AnimationDrawable) {
            draw = ((AnimationDrawable)spin).getFrame(frame);
        }
        else if (spin instanceof RotateDrawable) {
            spin.setLevel( frame*10000/getFrameSequenceLength() );
            draw = spin;
        }
        else if (spin instanceof Runnable || spin instanceof Animatable) {
            draw = spin;
        }
        // for now, we don't need this hack
//      else if ("android.graphics.drawable.AnimatedRotateDrawable".equals(spin.getClass().getName())) {
//          int totalFrame = getFrameSequenceLength();
//          canvas.rotate((frame*360)/totalFrame, x+width/2, y+height/2);
//          draw = spin;
//      }
        else {
            draw = spin;
            System.out.println("DO NOT KNOW HOW TO DRAW " + spin);
        }

        android.graphics.Canvas canvas = g.getCanvas();
        canvas.save();

        draw.setBounds(0, 0, getWidth(), getHeight());
        canvas.translate(g.getTranslateX()+getX(), g.getTranslateY()+getY());
        draw.draw(canvas);

        canvas.restore();
    }

    @Override
    public int getFrameSequenceLength() {
        if (spin instanceof AnimationDrawable) {
            return ((AnimationDrawable)spin).getNumberOfFrames();
        }
        if (spin instanceof Runnable) {
            return 12; // Android default implementation value.
        }
        if (spin instanceof RotateDrawable) {
            return 12; // a guess, this is used by the SE Xperia X10 Android 1.6 by the inverted spinner
        }
        if (spin instanceof Animatable) {
            return 12; // the default for android.graphics.drawable.AnimatedRotateDrawable
        }
        if ("android.graphics.drawable.AnimatedRotateDrawable".equals(spin.getClass().getName())) {
            return 12; // they have changed the interface this class uses so many times that we should really just check the class
        }

        System.out.println("DO NOT KNOW HOW TO getFrameSequenceLength "+spin);
        return 1; // we do not know how to animate this, so it only has 1 frame
    }

    private long lastSetFrameTime;

    @Override
    public void setFrame(int newFrame) {

        if (frame != newFrame) {

            // HACK 1: android.graphics.drawable.AnimatedRotateDrawable class implements
            // Runnable. Calling run() will make it rotate one position. We are
            // ignoring the requesting frame, but that is OK for a spinner.
            if (runnable != null) {

                // HACK 2: The same Sprite is shared between animations, and the "newFrame"
                // sequence of each of animation is independent, we need to somehow respond
                // to only of them, otherwise the spinner will spin a lot faster than intended.
                // 1 - If the frame set is the next from the previous one, we accept it.
                // 2 - Otherwise we accept it if the latest successful rotation happened
                // more than 200 ms ago.

                int nextFrame = (frame + 1) % getFrameSequenceLength();
                long now = System.currentTimeMillis();

                if (newFrame == nextFrame || (now - lastSetFrameTime) > 100) {
                    frame = newFrame;

                    runnable.run();
                    lastSetFrameTime = now;
                }
            }
            else {
                frame = newFrame;
            }
        }
    }
}
