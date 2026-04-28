package com.priyanshu.tickets.services;

import com.priyanshu.tickets.domain.entities.QrCode;
import com.priyanshu.tickets.domain.entities.Ticket;

import java.util.UUID;

public interface QrCodeService {

    QrCode generateQrCode(Ticket ticket);

    byte[] getQrCodeImageForUserAndTicket(UUID userId, UUID ticketId);
}

