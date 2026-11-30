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
package com.floreantpos.bo.actions;

import java.awt.event.ActionEvent;

import javax.swing.AbstractAction;

import com.floreantpos.bo.ui.SettingsPage;
import com.floreantpos.config.ui.ConfigurationView;

/** Sidebar item that opens a settings view as a Back Office page (see {@link SettingsPage}). */
public class SettingsPageAction extends AbstractAction {
	private final SettingsPage.ConfigurationViewFactory factory;

	public SettingsPageAction(String title, final Class<? extends ConfigurationView> viewClass) {
		this(title, () -> viewClass.newInstance());
	}

	public SettingsPageAction(String title, SettingsPage.ConfigurationViewFactory factory) {
		super(title);
		this.factory = factory;
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		SettingsPage.open((String) getValue(NAME), factory);
	}
}
