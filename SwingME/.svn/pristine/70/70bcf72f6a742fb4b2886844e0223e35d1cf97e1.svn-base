package net.yura.me4se;

import java.awt.BorderLayout;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Window;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.lang.reflect.Field;
import javax.microedition.midlet.ApplicationManager;
import javax.swing.JDialog;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import net.yura.mobile.gui.DesktopPane;
import net.yura.mobile.gui.KeyEvent;
import net.yura.mobile.gui.components.Component;
import net.yura.mobile.gui.components.Frame;
import net.yura.mobile.gui.layout.XULLoader;
import net.yura.mobile.gui.plaf.nimbus.NimbusLookAndFeel;
import org.me4se.JadFile;

/**
 * @author Yura Mamyrin
 */
public class ME4SEPanel extends Container {

    private ApplicationManager manager, oldManager;
    private DesktopPane desktop, oldDesktop;
    private Frame swingMEFrame;

    public DesktopPane getDesktopPane() {
        return desktop;
    }

    public ME4SEPanel() {
        setLayout( new BorderLayout() );

        // this can only be happening in 1 thread at a time

        oldManager = ApplicationManager.isInitialized() ? ApplicationManager.getInstance() : null;
        oldDesktop = DesktopPane.getDesktopPane();

        manager = ApplicationManager.createInstance(this, null );

        JadFile jad = new JadFile();
        jad.setValue("MIDlet-1", ",," + SingleFrameApplication.class.getName());
        manager.launch(jad, 0);

        desktop = DesktopPane.getDesktopPane();

        //((EmptyMidlet)Midlet.getMidlet()).parent = this;

        // todo find this from a better place
        desktop.setLookAndFeel( new NimbusLookAndFeel() );
        desktop.defaultSpace = XULLoader.adjustSizeToDensity(5);

        // set defaults in SwingME if system locale is not english
        DesktopPane.put("okText", UIManager.getString("OptionPane.okButtonText"));
        DesktopPane.put("cancelText", UIManager.getString("OptionPane.cancelButtonText"));
        DesktopPane.put("yesText", UIManager.getString("OptionPane.yesButtonText"));
        DesktopPane.put("noText", UIManager.getString("OptionPane.noButtonText"));

        //setPreferredSize(new Dimension(320,480)); // default same as Jesus Piece
    }

    public ApplicationManager getApplicationManager() {
        return manager;
    }

    public void destroy() {
        // can not use this as causes System.exit in all events
        // manager.destroy(true, false); // true will cause System.exit

        // TODO: in case we are still processing an event in swingme world, we want to let that finish before we kill everything
        try {
            Field man = ApplicationManager.class.getDeclaredField("manager");
            man.setAccessible(true);
            if (man.get(null) == manager) {
                // we want to set it back to the old 1 or it will end up trying to
                // create a new manager, and a new frame, then it may set that frame to visible
                // e.g. make me4sePanel1, make me4sePanel2, close me4sePanel2, goto me4sePanel1, click into textbox
                System.out.println("[ME4SEPanel] setting manager to old manager " + oldManager);
                man.set(null, oldManager);
                oldManager = null;
            }

            ((SingleFrameApplication)manager.active).destroyApp(true); // this will set desktop to null

            if (oldDesktop != null) {
                oldDesktop.showNotify();
                oldDesktop = null;
            }
        }
        catch(Exception ex) {
            throw new RuntimeException(ex);
        }
    }

    public java.awt.Component getComponent() {
        return getComponents()[0];
    }

    public void add(Component panel) {

        if (swingMEFrame!=null) {
            desktop.remove(swingMEFrame);
        }

        swingMEFrame = new Frame() {
            // do not allow anyone to close this window
            // if anyone tries, close the Swing Window instead
            public void setVisible(boolean b) {
                if (b) {
                    super.setVisible(b);
                }
                else {
                    SwingUtilities.getWindowAncestor(ME4SEPanel.this).setVisible(b);
                }
            }
        };
        swingMEFrame.setUndecorated(true);
        swingMEFrame.getContentPane().add(panel);
        swingMEFrame.setMaximum(true);
        //frame1.addWindowListener(this);   // this is not good enough as does not catch someone
                                            // calling "frame1.setVisible(false);" directly
        desktop.add(swingMEFrame);
    }

    public void showDialog(Window parent, String title) {

        JDialog dialog = parent instanceof java.awt.Frame ? new JDialog((java.awt.Frame)parent, title , true) : new JDialog((java.awt.Dialog)parent, title , true);
        dialog.setDefaultCloseOperation( JDialog.DO_NOTHING_ON_CLOSE );

        dialog.addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent evt) {
                desktop.keyPressed(KeyEvent.KEY_END);
                desktop.keyReleased(KeyEvent.KEY_END);
            }
        });

        dialog.getContentPane().add(this);
        dialog.pack();
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);

        // WAIT WAIT WAIT WAIT WAIT WAIT WAIT WAIT WAIT WAIT WAIT WAIT
        // WAIT WAIT WAIT WAIT WAIT WAIT WAIT WAIT WAIT WAIT WAIT WAIT
        
        // can be setVisible(false) from many different places
        // we want to make sure that in all cases we do a dispose
        dialog.dispose();
        
        // TODO can only show once per instance of a ME4SEPanel ?!
        destroy();
    }
    
    public Dimension getMinimumSize() {
        Dimension d = super.getPreferredSize();

        if (swingMEFrame!=null) {
            Dimension originalSize = new Dimension( swingMEFrame.getWidth(), swingMEFrame.getHeight());
            swingMEFrame.pack(); // TODO: does this really set the height right away to the min???
            Dimension packedSize = new Dimension(swingSizeFromj2MESize(swingMEFrame.getWidth()), swingSizeFromj2MESize(swingMEFrame.getHeight()));
            //System.out.println("d="+d);
            swingMEFrame.setSize(originalSize.width, originalSize.height);
            return packedSize;
        }

        return d;
    }

    public int swingSizeFromj2MESize(int size) {
        return (int)(size * manager.wrapper.scale);
    }

    public Dimension getPreferredSize() {
        Dimension d = super.getPreferredSize();
        if (d==null || d.width == 0 || d.height == 0) {
            return getMinimumSize();
        }
        return d;
    }
}
