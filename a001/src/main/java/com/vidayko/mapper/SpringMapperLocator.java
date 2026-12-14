/*
 * Copyright (c) 2025 Roman Vidayko
 * www.linkedin.com/in/roman-vidayko
 */

package com.vidayko.mapper;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import org.springframework.aop.support.AopUtils;
import org.springframework.core.ResolvableType;
import org.springframework.stereotype.Service;
import org.springframework.util.ClassUtils;

@Service
public class SpringMapperLocator implements MapperLocator {

  private final Map<MapperKey, RegisteredMapper> mappersByKey = new HashMap<>();
  private final Map<Class<?>, List<RegisteredMapper>> mappersBySource = new HashMap<>();

  public SpringMapperLocator(List<Mapper<? extends Source, ?>> mappers) {
    Objects.requireNonNull(mappers, "mappers must not be null");
    mappers.forEach(this::register);
  }

  private void register(Mapper<? extends Source, ?> mapper) {
    Objects.requireNonNull(mapper, "mapper must not be null");
    Class<?> targetClass = AopUtils.getTargetClass(mapper);
    ResolvableType mapperType = ResolvableType.forClass(targetClass).as(Mapper.class);
    Class<?> sourceType = mapperType.getGeneric(0).resolve();
    Class<?> targetType = mapperType.getGeneric(1).resolve();

    if (sourceType == null || targetType == null || !Source.class.isAssignableFrom(sourceType)) {
      throw new IllegalStateException(
          "Unable to resolve Mapper<S, T> types for " + targetClass.getName());
    }

    MapperKey key = new MapperKey(sourceType, targetType);
    if (mappersByKey.containsKey(key)) {
      throw new IllegalStateException(
          "Duplicate mapper registered for " + sourceType.getName() + " -> " + targetType.getName());
    }

    RegisteredMapper entry = new RegisteredMapper(sourceType, targetType, mapper);
    mappersByKey.put(key, entry);
    mappersBySource.computeIfAbsent(sourceType, ignored -> new ArrayList<>()).add(entry);
  }

  @Override
  @SuppressWarnings("unchecked")
  public <T> T map(Source source) {
    if (source == null) {
      throw new IllegalArgumentException("Source must not be null");
    }

    for (Class<?> candidate : candidateTypes(source.getClass())) {
      List<RegisteredMapper> matches = mappersBySource.get(candidate);
      if (matches == null || matches.isEmpty()) {
        continue;
      }
      if (matches.size() > 1) {
        throw new IllegalStateException(
            "Multiple mappers found for " + candidate.getName() + "; specify targetType");
      }
      return (T) invoke(matches.get(0).mapper(), source);
    }

    throw new IllegalArgumentException("No mapper available for " + source.getClass().getName());
  }

  @Override
  public <T> T map(Source source, Class<T> targetType) {
    if (source == null) {
      throw new IllegalArgumentException("Source must not be null");
    }
    if (targetType == null) {
      throw new IllegalArgumentException("Target type must not be null");
    }

    for (Class<?> candidate : candidateTypes(source.getClass())) {
      RegisteredMapper exact = mappersByKey.get(new MapperKey(candidate, targetType));
      if (exact != null) {
        return targetType.cast(invoke(exact.mapper(), source));
      }

      List<RegisteredMapper> bySource = mappersBySource.get(candidate);
      if (bySource != null) {
        List<RegisteredMapper> assignable = bySource.stream()
            .filter(entry -> targetType.isAssignableFrom(entry.targetType()))
            .toList();
        if (assignable.size() == 1) {
          return targetType.cast(invoke(assignable.get(0).mapper(), source));
        }
        if (assignable.size() > 1) {
          throw new IllegalStateException(
              "Multiple mappers found for " + candidate.getName() + " -> " + targetType.getName());
        }
      }
    }

    throw new IllegalArgumentException(
        "No mapper available for " + source.getClass().getName() + " -> " + targetType.getName());
  }

  @SuppressWarnings("unchecked")
  private <S extends Source, T> T invoke(Mapper<? extends Source, ?> mapper, Source source) {
    return ((Mapper<S, T>) mapper).map((S) source);
  }

  private Set<Class<?>> candidateTypes(Class<?> runtimeClass) {
    Set<Class<?>> candidates = new LinkedHashSet<>();
    candidates.add(runtimeClass);
    for (Class<?> iface : ClassUtils.getAllInterfacesForClassAsSet(runtimeClass)) {
      if (Source.class.isAssignableFrom(iface) && iface != Source.class) {
        candidates.add(iface);
      }
    }
    for (Class<?> superClass = runtimeClass.getSuperclass();
        superClass != null && superClass != Object.class;
        superClass = superClass.getSuperclass()) {
      if (Source.class.isAssignableFrom(superClass)) {
        candidates.add(superClass);
      }
    }
    return candidates;
  }

  private record MapperKey(Class<?> sourceType, Class<?> targetType) {
  }

  private record RegisteredMapper(
      Class<?> sourceType,
      Class<?> targetType,
      Mapper<? extends Source, ?> mapper) {
  }
}
