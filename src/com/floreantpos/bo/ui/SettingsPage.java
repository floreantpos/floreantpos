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
package com.floreantpos.bo.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.text.SimpleDateFormat;
import java.util.Date;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;

import com.floreantpos.config.ui.ConfigurationView;
import com.floreantpos.ui.dialog.POSMessageDialog;
import com.floreantpos.util.POSUtil;

/**
 * A settings view (the same kind as the Configuration tabs) shown as a Back Office page on the right, with its own
 * Save and Revert. Used for "Printers & Peripherals", and by plugins for their settings pages.
 */
public class SettingsPage extends JPanel {
	private static final Color LINE = new Color(0xD8, 0xDC, 0xE2);

	private final ConfigurationView view;
	private final JLabel lblStatus = new JLabel(" ");

	public SettingsPage(String title, ConfigurationView view) throws Exception {
		super(new BorderLayout());
		this.view = view;

		JLabel lblTitle = new JLabel(title);
		lblTitle.setFont(lblTitle.getFont().deriveFont(Font.BOLD, lblTitle.getFont().getSize2D() + 4f));
		lblStatus.setForeground(new Color(0x66, 0x66, 0x66));
		JButton btnRevert = new JButton("Revert");
		btnRevert.setToolTipText("Undo the changes that were not saved");
		JButton btnSave = new JButton("Save");
		btnSave.setFont(btnSave.getFont().deriveFont(Font.BOLD));

		JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
		actions.setOpaque(false);
		actions.add(lblStatus);
		actions.add(btnRevert);
		actions.add(btnSave);

		JPanel header = new JPanel(new BorderLayout());
		header.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, LINE), BorderFactory.createEmptyBorder(10, 14, 10, 10)));
		header.add(lblTitle, BorderLayout.WEST);
		header.add(actions, BorderLayout.EAST);
		add(header, BorderLayout.NORTH);

		if (view.getLayout() instanceof BorderLayout) {
			add(view, BorderLayout.CENTER); // the view lays itself out (and scrolls) to fill the page
		}
		else {
			JScrollPane scroll = new JScrollPane(view);
			scroll.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
			scroll.getVerticalScrollBar().setUnitIncrement(16);
			add(scroll, BorderLayout.CENTER);
		}

		view.initialize();
		btnSave.addActionListener(e -> save());
		btnRevert.addActionListener(e -> revert());
	}

	private void save() {
		try {
			if (view.save()) {
				lblStatus.setText("✓ Saved at " + new SimpleDateFormat("h:mm a").format(new Date()));
				lblStatus.setForeground(new Color(0x1E, 0x8E, 0x3E));
			}
		} catch (Exception e) {
			POSMessageDialog.showError(this, "Could not save: " + e.getMessage(), e);
		}
	}

	private void revert() {
		try {
			view.initialize();
			lblStatus.setText("Changes undone");
			lblStatus.setForeground(new Color(0x66, 0x66, 0x66));
		} catch (Exception e) {
			POSMessageDialog.showError(this, "Could not reload: " + e.getMessage(), e);
		}
	}

	/** Opens (or brings to front) a settings page in the Back Office content area. */
	public static void open(String title, ConfigurationViewFactory factory) {
		BackOfficeWindow window = POSUtil.getBackOfficeWindow();
		if (window == null) {
			return;
		}
		JTabbedPane tabs = window.getTabbedPane();
		int index = tabs.indexOfTab(title);
		if (index == -1) {
			try {
				tabs.addTab(title, new SettingsPage(title, factory.create()));
				index = tabs.indexOfTab(title);
			} catch (Exception e) {
				POSMessageDialog.showError(window, "Could not open " + title + ": " + e.getMessage(), e);
				return;
			}
		}
		tabs.setSelectedIndex(index);
	}

	/** Creates the view when the page is first opened. */
	public interface ConfigurationViewFactory {
		ConfigurationView create() throws Exception;
	}
}
