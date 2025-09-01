package nl.ivho.library.jobs.mapper.configuration;

import org.mapstruct.Builder;
import org.mapstruct.InjectionStrategy;
import org.mapstruct.MapperConfig;

@MapperConfig(
    componentModel = "spring",
    injectionStrategy = InjectionStrategy.CONSTRUCTOR,
    implementationPackage = "<PACKAGE_NAME>.gen.impl",
    builder = @Builder(disableBuilder = true)
)
public interface MapperConfiguration {
}
