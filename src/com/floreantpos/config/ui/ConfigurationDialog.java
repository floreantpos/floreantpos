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
package com.floreantpos.config.ui;

import java.awt.BorderLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;

import com.floreantpos.Messages;
import com.floreantpos.POSConstants;
import com.floreantpos.PosException;
import com.floreantpos.extension.ExtensionManager;
import com.floreantpos.extension.FloreantPlugin;
import com.floreantpos.extension.TicketImportPlugin;
import com.floreantpos.ui.dialog.POSDialog;
import com.floreantpos.ui.dialog.POSMessageDialog;
import com.floreantpos.util.POSUtil;

import net.miginfocom.swing.MigLayout;

public class ConfigurationDialog extends POSDialog implements ChangeListener, ActionListener {
	private static final String OK = com.floreantpos.POSConstants.OK;
	private static final String CANCEL = com.floreantpos.POSConstants.CANCEL;
	private JTabbedPane tabbedPane = new JTabbedPane();
	private List<ConfigurationView> views = new ArrayList<ConfigurationView>();
	/**
	 * Set when this dialog only hands plugin tabs to the Back Office Configuration page (plugins get a dialog in
	 * {@link FloreantPlugin#initConfigurationView(javax.swing.JDialog)}); such a dialog is never shown.
	 */
	private ConfigurationPage page;

	ConfigurationDialog(ConfigurationPage page) {
		super(POSUtil.getBackOfficeWindow(), true);
		this.page = page;
	}

	public ConfigurationDialog() {
		super(POSUtil.getBackOfficeWindow(), true);

		setTitle(Messages.getString("CONFIGURATION_WINDOW_TITLE")); //$NON-NLS-1$
		setLayout(new BorderLayout());

		JPanel contentPanel = new JPanel(new MigLayout("fill", "", "[fill,grow][]")); //$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$

		tabbedPane.addChangeListener(this);
		contentPanel.add(tabbedPane, "span, grow"); //$NON-NLS-1$

		addView(new RestaurantConfigurationView());
		addView(new TerminalConfigurationView());
		// printers and peripherals: Back Office > Printers & Peripherals
		addView(new CardConfigurationView());
		addView(new DatabaseConfigurationView());
		addView(new TaxConfigurationView());
		addView(new ButtonStyleConfigurationView());

		TicketImportPlugin ticketImportPlugin = (TicketImportPlugin) ExtensionManager
				.getPlugin(TicketImportPlugin.class);
		if (ticketImportPlugin != null) {
			addView(new TicketImportConfigurationView());
		}

		JPanel bottomPanel = new JPanel(new MigLayout("fill")); //$NON-NLS-1$

		JButton btnOk = new JButton(CANCEL);
		btnOk.addActionListener(this);
		bottomPanel.add(btnOk, "dock east, gaptop 5, gapbottom 10, gapright 10"); //$NON-NLS-1$
		JButton btnCancel = new JButton(OK);
		btnCancel.addActionListener(this);
		bottomPanel.add(btnCancel, "dock east, gapright 5, gaptop 5, gapbottom 10"); //$NON-NLS-1$

		add(bottomPanel, BorderLayout.SOUTH);
		setDefaultCloseOperation(DISPOSE_ON_CLOSE);

		for (FloreantPlugin plugin : ExtensionManager.getPlugins()) {
			plugin.initConfigurationView(this);
		}
		// addView(new OtherConfigurationView());

		add(contentPanel, BorderLayout.CENTER);
	}

	/**
	 * Opens at the given size, but never larger than the usable area of the screen the Back Office (or POS) window is
	 * on, centred on that screen.
	 */
	public void openFitted(int width, int height) {
		java.awt.Window ref = getOwner() != null && getOwner().isShowing() ? getOwner() : com.floreantpos.main.Application.getPosWindow();
		java.awt.GraphicsConfiguration gc = ref != null && ref.isShowing() ? ref.getGraphicsConfiguration() : getGraphicsConfiguration();
		java.awt.Rectangle b = gc.getBounds();
		java.awt.Insets in = java.awt.Toolkit.getDefaultToolkit().getScreenInsets(gc);
		java.awt.Rectangle work = new java.awt.Rectangle(b.x + in.left, b.y + in.top, b.width - in.left - in.right, b.height - in.top - in.bottom);
		int w = Math.min(width, work.width);
		int h = Math.min(height, work.height);
		setBounds(work.x + (work.width - w) / 2, work.y + (work.height - h) / 2, w, h);
		setCanceled(true);
		setVisible(true);
	}

	public void addView(ConfigurationView view) {
		if (page != null) {
			page.addView(view);
			return;
		}
		// Each tab scrolls, so a tall tab still fits a small (e.g. 1024x768) screen with OK / Cancel visible.
		javax.swing.JScrollPane scroll = new javax.swing.JScrollPane(view);
		scroll.setBorder(javax.swing.BorderFactory.createEmptyBorder());
		scroll.getVerticalScrollBar().setUnitIncrement(16);
		scroll.getHorizontalScrollBar().setUnitIncrement(16);
		views.add(view); // before addTab: adding the first tab selects it and loads its data via stateChanged
		tabbedPane.addTab(view.getName(), scroll);
	}

	@Override
	public void setVisible(boolean b) {
		super.setVisible(b);

		if (b) {
			stateChanged(null);
		}
	}

	public void stateChanged(ChangeEvent e) {
		int index = tabbedPane.getSelectedIndex();
		if (index < 0 || index >= views.size()) {
			return;
		}
		ConfigurationView view = views.get(index);
		if (!view.isInitialized()) {
			try {
				view.initialize();
			} catch (Exception e1) {
				POSMessageDialog.showError(this, POSConstants.ERROR_MESSAGE, e1);
			}
		}
	}

	public void actionPerformed(ActionEvent e) {
		if (OK.equalsIgnoreCase(e.getActionCommand())) {
			try {
				for (ConfigurationView view : views) {
					if (view.isInitialized()) {
						if (!view.save()) {
							return;
						}
					}
				}
				setCanceled(false);
				TerminalConfigurationView.restartPOS();
				dispose();
			} catch (PosException x) {
				POSMessageDialog.showError(this, x.getMessage());
			} catch (Exception x) {
				POSMessageDialog.showError(this, POSConstants.ERROR_MESSAGE, x);
			}
		}
		else if (CANCEL.equalsIgnoreCase(e.getActionCommand())) {
			setCanceled(true);
			dispose();
		}
	}

}
