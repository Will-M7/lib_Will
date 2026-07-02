package com.libwill.ventas.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.util.unit.DataSize;

@ConfigurationProperties(prefix = "libwill.pagos")
public record PagosStorageProperties(
        String storagePath,
        DataSize maxFileSize
) {
    public PagosStorageProperties {
        if (storagePath == null || storagePath.isBlank()) {
            storagePath = "storage/pagos/comprobantes";
        }
        if (maxFileSize == null) {
            maxFileSize = DataSize.ofMegabytes(5);
        }
    }
}
