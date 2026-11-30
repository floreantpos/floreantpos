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
 * What a print plugin reports back to the POS after it handled a print request.
 * The POS writes it to the action history, so it must say whether the paper really came out.
 */
public class PrintResult {
	private final boolean success;
	private final String printerName;
	private final int copies;
	private final String message;

	private PrintResult(boolean success, String printerName, int copies, String message) {
		this.success = success;
		this.printerName = printerName;
		this.copies = copies;
		this.message = message;
	}

	public static PrintResult printed(String printerName, int copies) {
		return new PrintResult(true, printerName, copies, null);
	}

	public static PrintResult printed(String printerName, int copies, String message) {
		return new PrintResult(true, printerName, copies, message);
	}

	public static PrintResult failed(String printerName, String message) {
		return new PrintResult(false, printerName, 0, message);
	}

	public boolean isSuccess() {
		return success;
	}

	public String getPrinterName() {
		return printerName;
	}

	public int getCopies() {
		return copies;
	}

	/** Free text for the log, for example "paper out" or "sent to queue". May be null. */
	public String getMessage() {
		return message;
	}

	@Override
	public String toString() {
		StringBuilder sb = new StringBuilder(success ? "OK" : "FAILED"); //$NON-NLS-1$ //$NON-NLS-2$
		if (printerName != null) {
			sb.append(" printer=").append(printerName); //$NON-NLS-1$
		}
		if (success) {
			sb.append(" copies=").append(copies); //$NON-NLS-1$
		}
		if (message != null && message.length() > 0) {
			sb.append(" - ").append(message); //$NON-NLS-1$
		}
		return sb.toString();
	}
}
