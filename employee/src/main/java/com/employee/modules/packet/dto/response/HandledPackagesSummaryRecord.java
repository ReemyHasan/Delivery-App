package com.employee.modules.packet.dto.response;

import com.employee.general.utils.PaginatedResponse;



public class HandledPackagesSummaryRecord<T> {
    private PaginatedResponse<T> paginatedResponse;
    private long confirmedPackages;
    private long rejectedPackages;

    public HandledPackagesSummaryRecord() {
    }

    public HandledPackagesSummaryRecord(PaginatedResponse<T> paginatedResponse, long confirmedPackages, long rejectedPackages) {
        this.paginatedResponse = paginatedResponse;
        this.confirmedPackages = confirmedPackages;
        this.rejectedPackages = rejectedPackages;
    }

    public PaginatedResponse<T> getPaginatedResponse() {
        return paginatedResponse;
    }

    public void setPaginatedResponse(PaginatedResponse<T> paginatedResponse) {
        this.paginatedResponse = paginatedResponse;
    }

    public long getConfirmedPackages() {
        return confirmedPackages;
    }

    public void setConfirmedPackages(long confirmedPackages) {
        this.confirmedPackages = confirmedPackages;
    }

    public long getRejectedPackages() {
        return rejectedPackages;
    }

    public void setRejectedPackages(long rejectedPackages) {
        this.rejectedPackages = rejectedPackages;
    }
}
