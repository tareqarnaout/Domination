package javax.microedition.lcdui;

import net.yura.ios.AppController;
import java.lang.reflect.Method;
import java.util.Vector;
import javax.microedition.midlet.MIDlet;
import apple.uikit.UIView;

public abstract class Displayable {

	protected CommandListener commandListener;
	private Vector<Command> commands = new Vector<Command>();

	private double width, height;
	private String title;

	public abstract void initDisplayable(AppController controller);

	public abstract UIView getView();

	public boolean isShown() {
		return Display.getDisplay(MIDlet.DEFAULT_MIDLET).getCurrent() == this;
	}

	public void setTitle(String object) {
		title = object;

		// TODO set app title
		throw new UnsupportedOperationException();
	}

	public String getTitle() {
		return title;
	}

	public void addCommand(Command command) {
		boolean added = false;
		for (int i = 0; i < this.commands.size(); i++) {
			Command found = this.commands.elementAt(i);
			if (found.getPriority() > command.getPriority()) {
				this.commands.insertElementAt(command, i);
				added = true;
				break;
			}
		}
		if (!added) {
			this.commands.addElement(command);
		}
	}

	public void removeCommand(Command command) {
		this.commands.removeElement(command);
	}

	public Vector<Command> getCommands() {
		return this.commands;
	}

	/**
	 * NOT MIDP!
	 */
	public CommandListener getCommandListener() {
		return this.commandListener;
	}

	public void setCommandListener(CommandListener commandListener) {
		this.commandListener = commandListener;
	}

	public final void fireSizeChanged(double w, double h) {
		width = w;
		height = h;
		try {
			sizeChanged((int)w, (int)h);
		}
		catch (Throwable e) {
			//Logger.warn(null, e);
			e.printStackTrace(); // TODO
		}
	}

	protected void sizeChanged(int w, int h) {

	}

	public int getWidth() {
		return (int) width;
	}

	public int getHeight() {
		return (int) height;
	}
}
