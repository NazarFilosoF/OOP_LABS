package org;

public record EtlResult(
        int extracted,
        int transformed,
        int loaded,
        int errors,
        long durationMs
) {}