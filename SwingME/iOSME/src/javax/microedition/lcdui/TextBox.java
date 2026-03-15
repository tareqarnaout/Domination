package javax.microedition.lcdui;

import net.yura.ios.AppController;
import net.yura.ios.CanvasView;
import javax.microedition.midlet.MIDlet;
import apple.uikit.UIView;

public class TextBox extends Screen {

    private final static boolean debug = false;

    private String text;
    private int maxSize;
    private int constraints;

    public TextBox(String title, String text, int maxSize, int constraints) {
        this.text = text;
        this.maxSize = maxSize;
        this.constraints = constraints;

        setTitle(title);
    }

    @Override
    public UIView getView() {
        return null;
    }

    private String title;
    public String getTitle() {
        return title;
    }
    public void setTitle(String title) {
        this.title = title;
    }

    /**
     * this is called so start the text entry by
     * @see net.yura.ios.NativeTextEntry
     */
    @Override
    public void initDisplayable(AppController controller) {
        Displayable displayable = Display.getDisplay(MIDlet.DEFAULT_MIDLET).getCurrent();
        if (displayable instanceof Canvas) {
            CanvasView canvas = ((Canvas) displayable).getView();
            canvas.openTextEntry();
        }
    }

    public int getMaxSize() {
        return this.maxSize;
    }

    public void setMaxSize(int maxSize) {
        this.maxSize = maxSize;
    }

    public String getString() {
        return this.text;
    }

    public void setString(String text) {
        this.text = text;
    }

    public int getConstraints() {
        return this.constraints;
    }

    public void setConstraints(int constraints) {
        this.constraints = constraints;
    }


    String initialInputMode;
    public void setInitialInputMode(String characterSubset) {
        initialInputMode = characterSubset;
    }
    public String getInitialInputMode() {
        return initialInputMode;
    }


    public void fireCommand(int type) {
        java.util.List<Command> commands = getCommands();
        for (Command command:commands) {
            if (command.getCommandType()==type) {
                CommandListener cl = getCommandListener();
                if (cl != null) {
                    cl.commandAction(command, this);
                }
                // we have found a command we can fire, now we can exit
                return;
            }
        }
        //#debug debug
        System.out.println("[TextBox] NO BUTTON FOUND! "+type);
    }
}
