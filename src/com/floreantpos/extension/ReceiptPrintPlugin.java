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
package com.floreantpos.extension;

/**
 * A plugin that takes over receipt printing (ticket, payment and refund receipts).
 * <p>
 * Order of precedence in the POS: a payment gateway that prints on its own terminal comes first, then this plugin,
 * then the built-in report printing.
 */
public interface ReceiptPrintPlugin extends FloreantPlugin {

	/**
	 * Print the receipt.
	 *
	 * @return the outcome, which the POS writes to the action history; or {@code null} to let the POS print it the
	 *         usual way (for example when the plugin is switched off for this terminal).
	 */
	PrintResult printReceipt(ReceiptPrintRequest request);

	/**
	 * The receipt as the plugin would print it, for on-screen views such as Order Info.
	 *
	 * @return a component showing the receipt, or {@code null} to let the POS show its built-in receipt view
	 */
	default java.awt.Component createReceiptView(ReceiptPrintRequest request) {
		return null;
	}
}
