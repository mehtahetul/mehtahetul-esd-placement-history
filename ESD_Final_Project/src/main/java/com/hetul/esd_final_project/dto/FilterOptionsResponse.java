package com.hetul.esd_final_project.dto;

import java.util.List;

/** Values for the filter drop-downs on the Placement History page. */
public record FilterOptionsResponse(
        List<Option> organisations,
        List<Integer> years,
        List<Option> domains,
        List<Option> specialisations,
        List<String> statuses
) {
    /** A drop-down entry: id + label. */
    public record Option(Long id, String name) {
    }
}
