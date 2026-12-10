package com.campus.skill_exchange.service;

import com.campus.skill_exchange.dto.ExchangeRequestDto;
import com.campus.skill_exchange.entity.ExchangeRequest;
import java.util.List;

/**
 * Service interface for managing peer exchange requests.
 */
public interface ExchangeRequestService {

    ExchangeRequest sendRequest(Long senderId, ExchangeRequestDto dto);

    ExchangeRequest acceptRequest(Long requestId, Long receiverId);

    ExchangeRequest rejectRequest(Long requestId, Long receiverId);

    ExchangeRequest getById(Long id);

    List<ExchangeRequest> getSentRequests(Long userId);

    List<ExchangeRequest> getReceivedRequests(Long userId);

    List<ExchangeRequest> getPendingReceivedRequests(Long userId);

    List<ExchangeRequest> getAcceptedRequests(Long userId);
}
