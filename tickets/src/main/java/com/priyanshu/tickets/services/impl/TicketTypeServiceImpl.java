package com.priyanshu.tickets.services.impl;

import com.priyanshu.tickets.domain.entities.Ticket;
import com.priyanshu.tickets.domain.entities.TicketStatusEnum;
import com.priyanshu.tickets.domain.entities.TicketType;
import com.priyanshu.tickets.domain.entities.User;
import com.priyanshu.tickets.repositories.TicketRepository;
import com.priyanshu.tickets.repositories.TicketTypeRepository;
import com.priyanshu.tickets.repositories.UserRepository;
import com.priyanshu.tickets.services.QrCodeService;
import com.priyanshu.tickets.services.TicketTypeService;
import com.priyanshu.tickets.exceptions.TicketTypeNotFoundException;
import com.priyanshu.tickets.exceptions.TicketsSoldOutException;
import com.priyanshu.tickets.exceptions.UserNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TicketTypeServiceImpl implements TicketTypeService {

    private final UserRepository userRepository;
    private final TicketTypeRepository ticketTypeRepository;
    private final TicketRepository ticketRepository;
    private final QrCodeService qrCodeService;

    @Override
    @Transactional
    public Ticket purchaseTicket(UUID userId, UUID ticketTypeId) {
        User user = userRepository.findById(userId).orElseThrow(() -> new UserNotFoundException(
                String.format("User with ID %s was not found", userId)
        ));

        TicketType ticketType = ticketTypeRepository.findByIdWithLock(ticketTypeId)
                .orElseThrow(() -> new TicketTypeNotFoundException(
                        String.format("Ticket type with ID %s was not found", ticketTypeId)
                ));

        int purchasedTickets = ticketRepository.countByTicketTypeId(ticketType.getId());
        Integer totalAvailable = ticketType.getTotalAvailable();

        if(purchasedTickets + 1 > totalAvailable) {
            throw new TicketsSoldOutException();
        }

        Ticket ticket = new Ticket();
        ticket.setStatus(TicketStatusEnum.PURCHASED);
        ticket.setTicketType(ticketType);
        ticket.setPurchaser(user);

        Ticket savedTicket = ticketRepository.save(ticket);
        qrCodeService.generateQrCode(savedTicket);

        return ticketRepository.save(savedTicket);
    }
}

