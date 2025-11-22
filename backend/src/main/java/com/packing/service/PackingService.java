package com.packing.service;

import com.packing.dao.PackingStatusDao;
import com.packing.model.PackingStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class PackingService {

    @Autowired
    private PackingStatusDao packingStatusDao;

    @Autowired
    private MarketplaceService marketplaceService;

    public PackingStatus confirmPacking(String clientName, String orderId) {
        MarketplaceService.PackingResponse response = marketplaceService.confirmPacking(clientName, orderId);
        
        PackingStatus status = new PackingStatus();
        status.setClientName(clientName);
        status.setOrderId(orderId);
        status.setStatus(response.isSuccess() ? "SUCCESS" : "ERROR");
        status.setErrorMessage(response.isSuccess() ? null : response.getErrorResponse());
        
        packingStatusDao.save(status);
        return status;
    }

    public PackingStatus getStatusByOrderId(String orderId) {
        return packingStatusDao.findByOrderId(orderId);
    }

    public List<PackingStatus> getAllStatuses() {
        return packingStatusDao.findAll();
    }
}

