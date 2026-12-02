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

/**
 * A Back Office page that can hold changes that are not saved yet. Back Office asks it before the page is left (another
 * sidebar item), closed (the tab's close button) or Back Office is closed.
 */
public interface UnsavedChangesGuard {

	/**
	 * @return true when the page may be left: nothing unsaved, or the user chose to save (and it saved) or to discard
	 *         the changes. False when the user wants to stay on the page.
	 */
	boolean confirmLeave();
}
