package com.oreo.insight.service;

import com.oreo.insight.dto.SalesDTOs;
import com.oreo.insight.entity.Sale;
import com.oreo.insight.repo.SalesRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class SalesService {

    private final SalesRepository salesRepository;

    public Sale createSale(SalesDTOs.CreateSaleRequest req, String username, boolean isBranchUser, String branchOfUser) {
        if (isBranchUser && branchOfUser != null && !branchOfUser.equals(req.getBranch())) {
            throw new SecurityException("BRANCH users can only create sales for their own branch");
        }
        Sale s = Sale.builder()
                .sku(req.getSku())
                .units(req.getUnits())
                .price(req.getPrice())
                .branch(req.getBranch())
                .soldAt(req.getSoldAt()!=null? req.getSoldAt() : Instant.now())
                .createdBy(username)
                .build();
        return salesRepository.save(s);
    }

    public Optional<Sale> findById(Long id) {
        return salesRepository.findById(id);
    }

    public List<Sale> list(Instant from, Instant to, String branch) {
        return salesRepository.findByDateRangeAndBranch(from, to, branch);
    }

    public Sale update(Long id, SalesDTOs.CreateSaleRequest req, boolean isBranchUser, String branchOfUser) {
        Sale s = salesRepository.findById(id).orElseThrow(() -> new RuntimeException("Not found"));
        if (isBranchUser && branchOfUser != null && !branchOfUser.equals(s.getBranch())) {
            throw new SecurityException("BRANCH cannot modify sales of other branches");
        }
        s.setSku(req.getSku());
        s.setUnits(req.getUnits());
        s.setPrice(req.getPrice());
        s.setBranch(req.getBranch());
        s.setSoldAt(req.getSoldAt()!=null? req.getSoldAt() : s.getSoldAt());
        return salesRepository.save(s);
    }

    public void delete(Long id) {
        salesRepository.deleteById(id);
    }
}
