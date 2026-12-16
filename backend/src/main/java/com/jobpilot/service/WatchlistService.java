package com.jobpilot.service;

import com.jobpilot.dto.NotificationDtos.WatchlistDto;
import com.jobpilot.entity.CompanyWatch;
import com.jobpilot.enums.JobStatus;
import com.jobpilot.exception.ApiException;
import com.jobpilot.repository.CompanyRepository;
import com.jobpilot.repository.CompanyWatchRepository;
import com.jobpilot.repository.JobRepository;
import com.jobpilot.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class WatchlistService {
    private final CompanyWatchRepository watches;
    private final CompanyRepository companies;
    private final JobRepository jobs;
    private final UserRepository users;

    public WatchlistService(CompanyWatchRepository watches, CompanyRepository companies, JobRepository jobs, UserRepository users) {
        this.watches = watches;
        this.companies = companies;
        this.jobs = jobs;
        this.users = users;
    }

    @Transactional(readOnly = true)
    public List<WatchlistDto> list(Long userId) {
        return watches.findByUser(userId).stream()
                .map(w -> new WatchlistDto(w.getCompany().getId(), w.getCompany().getName(),
                        jobs.countByCompanyIdAndStatus(w.getCompany().getId(), JobStatus.ACTIVE))).toList();
    }

    @Transactional
    public void add(Long userId, Long companyId) {
        var company = companies.findById(companyId).filter(c -> c.isApproved()).orElseThrow(() -> ApiException.notFound("Company"));
        if (watches.existsByUserIdAndCompanyId(userId, companyId)) return;
        CompanyWatch w = new CompanyWatch();
        w.setUser(users.getReferenceById(userId));
        w.setCompany(company);
        watches.save(w);
    }

    @Transactional
    public void remove(Long userId, Long companyId) {
        watches.deleteByUserIdAndCompanyId(userId, companyId);
    }
}
