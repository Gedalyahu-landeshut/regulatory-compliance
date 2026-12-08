package com.genericsoftware.regplatform.core.repository.referencedata;

import com.genericsoftware.regplatform.core.domain.referencedata.CodeGenerationSetting;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

/**
 * Repository for CodeGenerationSetting entities.
 *
 * <p>
 * Provides data access methods for code generation settings used to configure prefixes for different code types.
 *
 * @since 1.0
 */
@Repository
public interface CodeGenerationSettingRepository extends JpaRepository<CodeGenerationSetting, UUID> {

    /**
     * Finds a code generation setting by code type.
     *
     * @param codeType the code type (e.g., "RAW_MATERIAL")
     * @return optional containing the setting if found
     */
    Optional<CodeGenerationSetting> findByCodeType(String codeType);
}
