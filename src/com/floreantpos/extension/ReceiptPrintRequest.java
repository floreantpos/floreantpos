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

import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;

import com.floreantpos.model.PosTransaction;
import com.floreantpos.model.Printer;
import com.floreantpos.model.Ticket;
import com.floreantpos.model.User;

/**
 * Everything the POS knows about one receipt print, handed to a {@link ReceiptPrintPlugin}.
 */
public class ReceiptPrintRequest {

	public enum Type {
		/** Guest check / order receipt (print button, after settle). */
		TICKET,
		/** Same, with a tips line for the guest to fill in. */
		TICKET_WITH_TIPS,
		/** A named copy of the ticket, for example "Customer Copy" or "Driver Copy". */
		TICKET_COPY,
		/** Payment receipt after a transaction. */
		TRANSACTION,
		/** Refund receipt. */
		REFUND
	}

	private final Type type;
	private final Ticket ticket;
	private final PosTransaction transaction;
	private final String copyType;
	private final boolean printStoreCopy;
	private final boolean printCustomerCopy;
	private final Map<String, Object> properties;
	private final List<Printer> receiptPrinters;
	private final User user;
	private final Date requestTime = new Date();
	private final String source;

	public ReceiptPrintRequest(Type type, Ticket ticket, PosTransaction transaction, String copyType, boolean printStoreCopy,
			boolean printCustomerCopy, Map<String, Object> properties, List<Printer> receiptPrinters, User user, String source) {
		this.type = type;
		this.ticket = ticket;
		this.transaction = transaction;
		this.copyType = copyType;
		this.printStoreCopy = printStoreCopy;
		this.printCustomerCopy = printCustomerCopy;
		this.properties = properties == null ? Collections.<String, Object> emptyMap() : Collections.unmodifiableMap(properties);
		this.receiptPrinters = receiptPrinters == null ? Collections.<Printer> emptyList() : Collections.unmodifiableList(receiptPrinters);
		this.user = user;
		this.source = source;
	}

	public Type getType() {
		return type;
	}

	public Ticket getTicket() {
		return ticket;
	}

	/** The payment or refund transaction, or null for a plain ticket print. */
	public PosTransaction getTransaction() {
		return transaction;
	}

	/** "Customer Copy", "Driver Copy"... or null. */
	public String getCopyType() {
		return copyType;
	}

	/** For {@link Type#TRANSACTION}: whether the store (merchant) copy is wanted. */
	public boolean isPrintStoreCopy() {
		return printStoreCopy;
	}

	/** For {@link Type#TRANSACTION}: whether the customer copy is wanted. */
	public boolean isPrintCustomerCopy() {
		return printCustomerCopy;
	}

	/**
	 * The same values the POS gives its own receipt report: header lines, labels, formatted amounts, footer message,
	 * card information... Read-only.
	 */
	public Map<String, Object> getProperties() {
		return properties;
	}

	/** Receipt printers configured for this terminal (may be empty: then the default receipt printer is used). */
	public List<Printer> getReceiptPrinters() {
		return receiptPrinters;
	}

	/** The logged-in user who caused the print, or null. */
	public User getUser() {
		return user;
	}

	public Date getRequestTime() {
		return requestTime;
	}

	/** The screen or class that asked for the print, for the log. */
	public String getSource() {
		return source;
	}
}
