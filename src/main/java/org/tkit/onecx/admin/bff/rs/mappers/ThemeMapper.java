package org.tkit.onecx.admin.bff.rs.mappers;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.tkit.quarkus.rs.mappers.OffsetDateTimeMapper;

import gen.org.tkit.onecx.admin.bff.rs.internal.model.*;
import gen.org.tkit.onecx.theme.client.model.*;

@Mapper(uses = OffsetDateTimeMapper.class)
public interface ThemeMapper {
    CreateThemeRequest map(CreateThemeRequestDTO createThemeRequestDTO);

    ThemeDTO map(Theme theme);

    CreateThemeResponseDTO mapToCreate(CreateThemeResponse createThemeResponse);

    ThemeSearchCriteria mapSearchRequest(ThemeSearchCriteriaDTO themeSearchCriteriaDTO);

    @Mapping(target = "removeStreamItem", ignore = true)
    ThemePageResultDTO mapPageResult(ThemePageResult themePageResult);

    UpdateThemeRequest mapUpdate(UpdateThemeRequestDTO updateThemeRequestDTO);
}
