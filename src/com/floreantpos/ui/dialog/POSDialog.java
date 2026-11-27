/**
 * ************************************************************************
 * * The contents of this file are subject to the MRPL 1.2
 * * (the  "License"),  being   the  Mozilla   Public  License
 * * Version 1.1  with a permitted attribution clause; you may not  use this
 * * file except in compliance with the License. You  may  obtain  a copy of
 * * the License at http://www.floreantpos.org/license.html
 * * Software distributed under the License  is  distributed  on  an "AS IS"
 * * basis, WITHOUT WARRANTY OF ANY KIND, either express or implied. See the
 * * License for the specific  language  governing  rights  and  limitations
 * * under the License.
 * * The Original Code is FLOREANT POS.
 * * The Initial Developer of the Original Code is OROCUBE LLC
 * * All portions are Copyright (C) 2015 OROCUBE LLC
 * * All Rights Reserved.
 * ************************************************************************
 */
package com.floreantpos.ui.dialog;

import java.awt.Frame;
import java.awt.GraphicsConfiguration;
import java.awt.GraphicsEnvironment;
import java.awt.HeadlessException;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.Toolkit;
import java.awt.Window;

import javax.swing.JDialog;
import javax.swing.JFrame;

import com.floreantpos.config.TerminalConfig;
import com.floreantpos.main.Application;

public class POSDialog extends JDialog {
	protected boolean canceled = true;

	public POSDialog() throws HeadlessException {
		super(Application.getPosWindow(), true);
		initUI();
	}
	
	public POSDialog(Frame owner, boolean modal) {
		super(owner, modal);
		
		initUI();
		setIconImage(Application.getPosWindow().getIconImage());
	}

//	public POSDialog(Window owner) {
//		this(owner, "");
//	}
//
	public POSDialog(Window owner, String title) {
		this(owner, title, true);

		initUI();
	}
	
	public POSDialog(Window owner, String title, boolean modal) {
		super(owner, title, modal ? ModalityType.APPLICATION_MODAL: ModalityType.MODELESS);
		
		initUI();
	}
	
	protected void initUI() {}

	public void open() {
		canceled = true;
		
		if (isUndecorated()) {
			Window owner = getOwner();
			if (owner instanceof JFrame) {
				JFrame frame = (JFrame) owner;
				setLocationRelativeTo(frame.getContentPane());
			}
			else {
				setLocationRelativeTo(owner);
			}

		}
		else {
			setLocationRelativeTo(getOwner());
		}
		centerOnPosWindow();
		fitToScreen(this);
		setVisible(true);
	}

	/**
	 * Keeps a window inside the usable area of the screen it belongs to (the owner's screen, else the POS window's):
	 * never larger than that area, and moved back inside if it hangs off an edge. Stops fixed-size dialogs from
	 * hiding their buttons on small screens such as 1024x768.
	 */
	/**
	 * Centres the dialog on its owner, or on the POS window when the owner is not showing yet (e.g. at startup), so it
	 * does not open centred on the primary monitor and then get pushed to the edge of the POS monitor.
	 */
	private void centerOnPosWindow() {
		Window ref = getOwner() != null && getOwner().isShowing() ? getOwner() : Application.getPosWindow();
		if (ref == null || !ref.isShowing() || getWidth() <= 0) {
			return;
		}
		Rectangle r = ref.getBounds();
		setLocation(r.x + (r.width - getWidth()) / 2, r.y + (r.height - getHeight()) / 2);
	}

	public static void fitToScreen(Window window) {
		try {
			Window ref = window.getOwner() != null && window.getOwner().isShowing() ? window.getOwner() : Application.getPosWindow();
			GraphicsConfiguration gc = ref != null && ref.isShowing() ? ref.getGraphicsConfiguration() : window.getGraphicsConfiguration();
			if (gc == null) {
				return;
			}
			Rectangle b = gc.getBounds();
			Insets in = Toolkit.getDefaultToolkit().getScreenInsets(gc);
			Rectangle work = new Rectangle(b.x + in.left, b.y + in.top, b.width - in.left - in.right, b.height - in.top - in.bottom);
			Rectangle r = window.getBounds();
			if (r.width <= 0 || r.height <= 0) {
				return;
			}
			int w = Math.min(r.width, work.width);
			int h = Math.min(r.height, work.height);
			int x = Math.max(work.x, Math.min(r.x, work.x + work.width - w));
			int y = Math.max(work.y, Math.min(r.y, work.y + work.height - h));
			if (!work.contains(r)) {
				// It did not fit where it was placed (e.g. centred on another monitor): centre it on this screen
				// instead of leaving it pushed against an edge.
				x = work.x + (work.width - w) / 2;
				y = work.y + (work.height - h) / 2;
			}
			if (w != r.width || h != r.height || x != r.x || y != r.y) {
				window.setBounds(x, y, w, h);
			}
		} catch (Exception ignored) {
		}
	}
	
	public void openFullScreen() {
		canceled = true;
		setBounds(getPosScreenBounds());
		if (TerminalConfig.isFullscreenMode()) {
			setUndecorated(true);
		}
		setVisible(true);
	}
	
	public void openUndecoratedFullScreen() {
		canceled = true;
		setBounds(getPosScreenBounds());
		setUndecorated(true);
		setVisible(true);
	}

	/**
	 * Usable area (without the taskbar) of the monitor the POS is on. With several monitors this keeps full-screen
	 * dialogs on the POS monitor and sized to it, not on the primary monitor.
	 */
	protected Rectangle getPosScreenBounds() {
		Window ref = getOwner();
		if (ref == null || !ref.isShowing()) {
			ref = Application.getPosWindow();
		}
		GraphicsConfiguration gc = (ref != null && ref.isShowing()) ? ref.getGraphicsConfiguration() : null;
		if (gc == null) {
			return GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
		}
		Rectangle b = gc.getBounds();
		Insets in = Toolkit.getDefaultToolkit().getScreenInsets(gc);
		return new Rectangle(b.x + in.left, b.y + in.top, b.width - in.left - in.right, b.height - in.top - in.bottom);
	}

	public boolean isCanceled() {
		return canceled;
	}

	public void setCanceled(boolean canceled) {
		this.canceled = canceled;
	}
}
