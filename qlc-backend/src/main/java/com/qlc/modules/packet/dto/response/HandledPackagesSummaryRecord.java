package com.qlc.modules.packet.dto.response;

import com.qlc.general.utils.PaginatedResponse;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;



@Data
@AllArgsConstructor
@NoArgsConstructor
public class HandledPackagesSummaryRecord<T> {
    private PaginatedResponse<T> paginatedResponse;
    private long confirmedPackages;
    private long rejectedPackages;
}
