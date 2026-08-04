package com.vldr2212.twofactorauth.properties;

import io.smallrye.config.ConfigMapping;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

@ConfigMapping(prefix = "app.utils")
public interface UtilsProperties {

   @NotBlank
   String secret();

   @Min(1)
   @Positive
   int codeTtlMin();

   @Min(1)
   @Positive
   int maxAttempts();

}
