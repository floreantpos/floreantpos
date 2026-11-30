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
package com.floreantpos.ui;

import java.awt.AWTEvent;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Toolkit;
import java.awt.event.AWTEventListener;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;
import java.text.SimpleDateFormat;

import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSeparator;
import javax.swing.Timer;

import com.floreantpos.IconFactory;
import com.floreantpos.Messages;
import com.floreantpos.actions.ClockInOutAction;
import com.floreantpos.actions.HomeScreenViewAction;
import com.floreantpos.actions.LogoutAction;
import com.floreantpos.actions.ShowBackofficeAction;
import com.floreantpos.actions.ShutDownAction;
import com.floreantpos.actions.SwithboardViewAction;
import com.floreantpos.bo.ui.explorer.QuickMaintenanceExplorer;
import com.floreantpos.config.TerminalConfig;
import com.floreantpos.main.Application;
import com.floreantpos.model.User;
import com.floreantpos.model.UserPermission;
import com.floreantpos.swing.POSToggleButton;
import com.floreantpos.swing.PosButton;
import com.floreantpos.swing.PosUIManager;
import com.floreantpos.swing.TransparentPanel;
import com.floreantpos.ui.views.IView;
import com.floreantpos.ui.views.SwitchboardView;
import com.floreantpos.ui.views.TableMapView;
import com.floreantpos.ui.views.order.OrderView;
import com.floreantpos.ui.views.order.RootView;
import com.floreantpos.util.PosGuiUtil;

import net.miginfocom.swing.MigLayout;

public class HeaderPanel extends JPanel {
	private static final SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd yyyy, hh:mm:ss aaa"); //$NON-NLS-1$

	private Timer autoLogoffTimer;

	private String userString = Messages.getString("PosMessage.70"); //$NON-NLS-1$
	private String terminalString = Messages.getString("TERMINAL_LABEL"); //$NON-NLS-1$

	private JLabel logoffLabel;
	private PosButton btnHomeScreen;
	private POSToggleButton btnMaintainance;
	private PosButton btnOthers;
	private PosButton btnDrawer;
	private PosButton btnSwithboardView;
	private PosButton btnLogout;
	private PosButton btnClockOUt;
	private PosButton btnShutdown;
	private PosButton btnOpenOrders;
	private JPanel buttonPanel;

	private int btnSize;

	private QuickMaintenanceExplorer quickMaintenancePanel;

	public HeaderPanel() {
		//	super(new MigLayout("ins 2 2 0 2,hidemode 3", "[][fill, grow][]", "")); //$NON-NLS-1$  //$NON-NLS-2$  //$NON-NLS-3$
		super(new BorderLayout());
		setOpaque(true);
		setBackground(Color.white);

		buttonPanel = new JPanel(new MigLayout("hidemode 3, gapx " + PosUIManager.getSize(6), "", ""));
		buttonPanel.setBackground(Color.white);

		JLabel logoLabel = new JLabel(IconFactory.getIcon("/ui_icons/", "header-logo.png")); //$NON-NLS-1$ //$NON-NLS-2$
		//	add(logoLabel);
		add(logoLabel, BorderLayout.WEST);

		TransparentPanel statusPanel = new TransparentPanel(new MigLayout("hidemode 3, fill, ins 0, gap 0")); //$NON-NLS-1$
		logoffLabel = new JLabel();
		logoffLabel.setFont(logoffLabel.getFont().deriveFont(Font.BOLD));
		logoffLabel.setHorizontalAlignment(JLabel.CENTER);
		logoffLabel.setVerticalAlignment(JLabel.TOP);
		statusPanel.add(logoffLabel, "newline, growx"); //$NON-NLS-1$

		//add(statusPanel, "grow"); //$NON-NLS-1$
		add(statusPanel, BorderLayout.CENTER);

		btnSize = PosUIManager.getSize(60);

		quickMaintenancePanel = new QuickMaintenanceExplorer();

		btnHomeScreen = new PosButton(new HomeScreenViewAction(false, true));
		buttonPanel.add(btnHomeScreen, buttonConstraint());

		btnOpenOrders = new PosButton();
		btnOpenOrders.setToolTipText("Hold this order and switch to another open order"); //$NON-NLS-1$
		btnOpenOrders.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				com.floreantpos.ui.views.order.OpenOrdersDialog.showAndSwitch();
			}
		});
		labelButton(btnOpenOrders, "Open Orders", IconFactory.getIcon("/ui_icons/", "edit_ticket.png")); //$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$
		buttonPanel.add(btnOpenOrders, buttonConstraint()); //$NON-NLS-1$

		btnMaintainance = new POSToggleButton();
		btnMaintainance.setIcon(IconFactory.getIcon("/ui_icons/", "quick_setting.png")); //$NON-NLS-1$ //$NON-NLS-2$
		btnMaintainance.addActionListener(new ActionListener() {

			@Override
			public void actionPerformed(ActionEvent e) {
				RootView.getInstance().setMaintenanceMode(btnMaintainance.isSelected());
				updateViewToMaintenanceMode(btnMaintainance.isSelected());
				IView view = RootView.getInstance().getCurrentView();
				if (view instanceof OrderView) {
					OrderView.getInstance().getCategoryView().initialize();
				}
				else if (view instanceof TableMapView) {
					TableMapView.getInstance().updateView();
				}
				else if (view instanceof SwitchboardView) {
					SwitchboardView.getInstance().rendererOrderPanel();
				}
			}
		});
		buttonPanel.add(btnMaintainance, buttonConstraint()); //$NON-NLS-1$
		btnMaintainance.setVisible(false);

		btnSwithboardView = new PosButton(new SwithboardViewAction(false, true));
		buttonPanel.add(btnSwithboardView, buttonConstraint()); //$NON-NLS-1$
		btnSwithboardView.setVisible(false);

		btnOthers = new PosButton(new ShowBackofficeAction(false, false)); // opens Back Office directly
		btnOthers.setIcon(IconFactory.getIcon("btn_backoffice.png")); //$NON-NLS-1$ same icon as on the login screen
		btnOthers.setToolTipText("Back Office"); //$NON-NLS-1$
		buttonPanel.add(btnOthers, buttonConstraint()); //$NON-NLS-1$

		btnDrawer = new PosButton();
		btnDrawer.setIcon(makeDrawerIcon(PosUIManager.getSize(28), new Color(0x1E, 0x2D, 0x3D)));
		btnDrawer.setToolTipText("Cash & Card Management");
		btnDrawer.addActionListener(new ActionListener() {
			@Override public void actionPerformed(ActionEvent e) {
				com.floreantpos.ui.dialog.CashCardManagementDialog dialog =
						new com.floreantpos.ui.dialog.CashCardManagementDialog();
				dialog.setVisible(true);
			}
		});
		buttonPanel.add(btnDrawer, buttonConstraint()); //$NON-NLS-1$

		btnClockOUt = new PosButton(new ClockInOutAction(false, true));
		buttonPanel.add(btnClockOUt, buttonConstraint()); //$NON-NLS-1$

		btnLogout = new PosButton(new LogoutAction(false, true));
		btnLogout.setToolTipText(Messages.getString("Logout")); //$NON-NLS-1$
		buttonPanel.add(btnLogout, buttonConstraint()); //$NON-NLS-1$

		btnShutdown = new PosButton(new ShutDownAction(false, true));

		btnShutdown.setIcon(IconFactory.getIcon("/ui_icons/", "shutdown.png")); //$NON-NLS-1$ //$NON-NLS-2$
		btnShutdown.setToolTipText(Messages.getString("Shutdown")); //$NON-NLS-1$
		buttonPanel.add(btnShutdown, buttonConstraint()); //$NON-NLS-1$

		labelButton(btnHomeScreen, "Home", btnHomeScreen.getIcon()); //$NON-NLS-1$
		labelButton(btnMaintainance, "Quick Setup", btnMaintainance.getIcon()); //$NON-NLS-1$
		labelButton(btnSwithboardView, "Switchboard", btnSwithboardView.getIcon()); //$NON-NLS-1$
		labelButton(btnOthers, "Back Office", btnOthers.getIcon()); //$NON-NLS-1$
		labelButton(btnDrawer, "Drawer", makeDrawerIcon(PosUIManager.getSize(22), new Color(0x1E, 0x2D, 0x3D))); //$NON-NLS-1$
		labelButton(btnClockOUt, "Clock In/Out", btnClockOUt.getIcon()); //$NON-NLS-1$
		labelButton(btnLogout, "Logout", btnLogout.getIcon()); //$NON-NLS-1$
		labelButton(btnShutdown, "Shutdown", btnShutdown.getIcon()); //$NON-NLS-1$

		buttonPanel.add(quickMaintenancePanel);
		quickMaintenancePanel.setVisible(false);

		add(buttonPanel, BorderLayout.EAST);

		// Small screens (e.g. 1024 wide): when names do not fit, the buttons show icons only (names stay as tooltips).
		addComponentListener(new java.awt.event.ComponentAdapter() {
			@Override
			public void componentResized(java.awt.event.ComponentEvent e) {
				fitButtonLabels();
			}
		});

		add(new JSeparator(JSeparator.HORIZONTAL), BorderLayout.SOUTH);

		//add(new JSeparator(JSeparator.HORIZONTAL), "newline, span 7, grow, gap 0"); //$NON-NLS-1$

		if (TerminalConfig.isAutoLogoffEnable()) {
			autoLogoffTimer = new Timer(1000, new AutoLogoffHandler());
		}
	}

	/** Wider header buttons: small icon on the left, name on the right. */
	private String buttonConstraint() {
		return "wmin " + PosUIManager.getSize(104) + ", h " + btnSize + "!"; //$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$
	}

	private static void labelButton(javax.swing.AbstractButton button, String text, javax.swing.Icon icon) {
		int size = PosUIManager.getSize(22);
		if (icon instanceof javax.swing.ImageIcon && (icon.getIconWidth() != size || icon.getIconHeight() != size)) {
			icon = new javax.swing.ImageIcon(((javax.swing.ImageIcon) icon).getImage().getScaledInstance(size, size, java.awt.Image.SCALE_SMOOTH));
		}
		button.setUI(new com.floreantpos.swing.RaisedRoundButtonUI());
		button.setIcon(icon);
		button.setText(text);
		button.putClientProperty("header.label", text); //$NON-NLS-1$
		if (button.getToolTipText() == null) {
			button.setToolTipText(text);
		}
		button.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
		button.setIconTextGap(PosUIManager.getSize(6));
		button.setFont(button.getFont().deriveFont(Font.BOLD, (float) PosUIManager.getFontSize(13)));
		button.setForeground(new Color(0x1E, 0x2D, 0x3D));
		button.setMargin(new java.awt.Insets(0, PosUIManager.getSize(10), 0, PosUIManager.getSize(12)));
	}

	private boolean labelsHidden;

	@Override
	public void doLayout() {
		fitButtonLabels(); // also when the header first appears or buttons are shown/hidden, not only on resize
		super.doLayout();
	}

	private void fitButtonLabels() {
		int available = getWidth() - (getComponentCount() > 0 ? getComponent(0).getPreferredSize().width : 0) - PosUIManager.getSize(20);
		if (available <= 0) {
			return;
		}
		setLabelsShown(labeledWidth() <= available);
	}

	/**
	 * Width the button row needs with names shown, measured from fonts and icons (without changing any button), so it
	 * can be checked during layout.
	 */
	private int labeledWidth() {
		int gap = PosUIManager.getSize(6);
		int width = PosUIManager.getSize(14); // panel insets
		int count = 0;
		for (java.awt.Component c : buttonPanel.getComponents()) {
			if (!c.isVisible()) {
				continue;
			}
			count++;
			if (c instanceof javax.swing.AbstractButton && ((javax.swing.AbstractButton) c).getClientProperty("header.label") != null) { //$NON-NLS-1$
				javax.swing.AbstractButton b = (javax.swing.AbstractButton) c;
				String label = b.getClientProperty("header.label").toString(); //$NON-NLS-1$
				java.awt.Insets in = b.getInsets();
				int w = in.left + in.right + b.getFontMetrics(b.getFont()).stringWidth(label) + PosUIManager.getSize(8);
				if (b.getIcon() != null) {
					w += b.getIcon().getIconWidth() + b.getIconTextGap();
				}
				width += Math.max(PosUIManager.getSize(104), w);
			}
			else {
				width += c.getPreferredSize().width;
			}
		}
		return width + Math.max(0, count - 1) * gap;
	}

	private void setLabelsShown(boolean shown) {
		if (labelsHidden == !shown) {
			return;
		}
		labelsHidden = !shown;
		for (java.awt.Component c : buttonPanel.getComponents()) {
			if (c instanceof javax.swing.AbstractButton) {
				javax.swing.AbstractButton b = (javax.swing.AbstractButton) c;
				Object label = b.getClientProperty("header.label"); //$NON-NLS-1$
				if (label != null) {
					b.setText(shown ? label.toString() : null);
				}
			}
		}
		net.miginfocom.swing.MigLayout layout = (net.miginfocom.swing.MigLayout) buttonPanel.getLayout();
		for (java.awt.Component c : buttonPanel.getComponents()) {
			if (c instanceof javax.swing.AbstractButton && ((javax.swing.AbstractButton) c).getClientProperty("header.label") != null) { //$NON-NLS-1$
				layout.setComponentConstraints(c, shown ? buttonConstraint() : "w " + btnSize + "!, h " + btnSize + "!"); //$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$
			}
		}
		buttonPanel.revalidate();
	}

	private void updateView() {
		User currentUser = Application.getCurrentUser();
		// No user when auto log-off happened meanwhile (e.g. while on the payment screen): nothing to show for them.
		boolean hasPermission = currentUser != null && TerminalConfig.isAllowedQuickMaintenance()
				&& (currentUser.isAdministrator() || currentUser.hasPermission(UserPermission.QUICK_MAINTENANCE));
		btnMaintainance.setVisible(hasPermission);
		quickMaintenancePanel.setVisible(btnMaintainance.isSelected() && hasPermission);
	}

	@Override
	public void setVisible(boolean aFlag) {
		super.setVisible(aFlag);

		if (aFlag) {
			updateView();
		}
	}

	class AutoLogoffHandler implements ActionListener, AWTEventListener {
		int countDown = TerminalConfig.getAutoLogoffTime();

		public AutoLogoffHandler() {
			Toolkit.getDefaultToolkit().addAWTEventListener(this, AWTEvent.KEY_EVENT_MASK | AWTEvent.MOUSE_EVENT_MASK | AWTEvent.MOUSE_MOTION_EVENT_MASK);
		}

		@Override
		public void eventDispatched(AWTEvent event) {
			reset();
		}

		@Override
		public void actionPerformed(ActionEvent e) {
			if (!isShowing()) {
				autoLogoffTimer.stop();
				return;
			}

			if (!TerminalConfig.isAutoLogoffEnable()) {
				return;
			}

			if (PosGuiUtil.isModalDialogShowing()) {
				reset();
				return;
			}

			--countDown;
			int min = countDown / 60;
			int sec = countDown % 60;

			logoffLabel.setText(Messages.getString("HeaderPanel.0") + min + ":" + sec); //$NON-NLS-1$ //$NON-NLS-2$

			if (countDown == 0) {
				//Application.getInstance().doLogout();
				Application.getInstance().doAutoLogout();
			}
		}

		public void reset() {
			logoffLabel.setText(""); //$NON-NLS-1$
			countDown = TerminalConfig.getAutoLogoffTime();

			autoLogoffTimer.setInitialDelay(5 * 1000);
			autoLogoffTimer.restart();
		}
	}

	public void updateViewToMaintenanceMode(boolean enable) {
		boolean selected = btnMaintainance.isSelected();

		btnHomeScreen.setVisible(!selected);
		btnOthers.setVisible(!selected);
		btnSwithboardView.setVisible(false); // hidden: Open Orders replaces it
		btnClockOUt.setVisible(!selected);
		btnLogout.setVisible(!selected);
		btnShutdown.setVisible(!selected);
		btnOthers.setVisible(!selected);
		quickMaintenancePanel.setVisible(selected);
	}

	public void updateOthersFunctionsView(boolean enable) {
		boolean selected = btnMaintainance.isSelected();

		btnHomeScreen.setVisible(!selected);
		btnOthers.setVisible(!selected);
		btnSwithboardView.setVisible(false); // hidden: Open Orders replaces it
		btnClockOUt.setVisible(!selected);
		btnLogout.setVisible(!selected);
		btnShutdown.setVisible(!selected);
		btnOthers.setVisible(!selected && enable);
		quickMaintenancePanel.setVisible(selected);
	}

	public void updateSwitchBoardView(boolean enable) {
		boolean selected = btnMaintainance.isSelected();

		btnHomeScreen.setVisible(!selected);
		btnOthers.setVisible(!selected);
		btnSwithboardView.setVisible(false); // hidden: Open Orders replaces it
		btnClockOUt.setVisible(!selected);
		btnLogout.setVisible(!selected);
		btnShutdown.setVisible(!selected);
		btnSwithboardView.setVisible(false); // hidden: Open Orders replaces it
		quickMaintenancePanel.setVisible(selected);
	}

	/*public void updateOthersFunctionsView(String viewName) {
		btnOthers.setVisible(!viewName.equals(SwitchboardOtherFunctionsView.VIEW_NAME));
	}

	public void updateSwitchBoardView(String viewName) {
		btnSwithboardView.setVisible(false); // hidden: Open Orders replaces it
	}*/

	public void updateHomeView(boolean enable) {
		btnHomeScreen.setVisible(enable);
	}

	/**
	 * Cash-drawer / point-of-sale icon painted at run time so no external PNG
	 * is needed. Looks like a small register with a drawer slot and pull.
	 */
	private static ImageIcon makeDrawerIcon(int size, Color color) {
		BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g2 = img.createGraphics();
		try {
			g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			g2.setColor(color);
			float stroke = Math.max(1.6f, size / 14f);
			g2.setStroke(new BasicStroke(stroke, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

			int pad     = Math.round(size * 0.10f);
			int top     = pad;
			int left    = pad;
			int right   = size - pad;
			int bottom  = size - pad;
			int topBoxH = Math.round(size * 0.28f);          // small display screen on top
			int midY    = top + topBoxH + Math.round(size * 0.06f);

			// Display screen on top
			g2.drawRoundRect(left, top, right - left, topBoxH, 3, 3);

			// Register body
			g2.drawRoundRect(left, midY, right - left, bottom - midY, 4, 4);

			// Drawer slot line across the middle of the body
			int slotY = midY + (bottom - midY) / 2;
			g2.drawLine(left + Math.round(stroke), slotY, right - Math.round(stroke), slotY);

			// Little drawer pull centred under the slot
			int pullW = Math.round(size * 0.18f);
			int pullH = Math.max(2, Math.round(size * 0.05f));
			int pullX = (size - pullW) / 2;
			int pullY = slotY + Math.round(size * 0.04f);
			g2.fillRoundRect(pullX, pullY, pullW, pullH, 2, 2);
		} finally {
			g2.dispose();
		}
		return new ImageIcon(img);
	}
}
