/*
 * Copyright (c) 2025 Roman Vidayko
 * www.linkedin.com/in/roman-vidayko
 */

package com.vidayko.mapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.Serializable;
import java.util.List;
import org.aopalliance.intercept.MethodInterceptor;
import org.junit.jupiter.api.Test;
import org.springframework.aop.framework.ProxyFactory;

class SpringMapperLocatorTest {

  interface PrimaryContext extends Source {
    String value();
  }

  static class MultiInterfaceContext implements Serializable, Comparable<MultiInterfaceContext>,
      PrimaryContext {

    private final String value;

    MultiInterfaceContext(String value) {
      this.value = value;
    }

    @Override
    public String value() {
      return value;
    }

    @Override
    public int compareTo(MultiInterfaceContext other) {
      return value.compareTo(other.value);
    }
  }

  static class BaseSource implements Source {
    private final String value;

    BaseSource(String value) {
      this.value = value;
    }

    String value() {
      return value;
    }
  }

  static class DerivedSource extends BaseSource {
    DerivedSource(String value) {
      super(value);
    }
  }

  record ConcreteOnlySource(int number) implements Source {
  }

  abstract static class AbstractMapper<S extends Source, T> implements Mapper<S, T> {
  }

  static class PrimaryMapper extends AbstractMapper<PrimaryContext, String> {
    @Override
    public String map(PrimaryContext source) {
      return "primary:" + source.value();
    }
  }

  static class BaseSourceMapper implements Mapper<BaseSource, String> {
    @Override
    public String map(BaseSource source) {
      return "base:" + source.value();
    }
  }

  static class ConcreteSourceMapper implements Mapper<ConcreteOnlySource, Integer> {
    @Override
    public Integer map(ConcreteOnlySource source) {
      return source.number() * 2;
    }
  }

  static class ConcreteSourceToStringMapper implements Mapper<ConcreteOnlySource, String> {
    @Override
    public String map(ConcreteOnlySource source) {
      return "num=" + source.number();
    }
  }

  @Test
  void resolvesMultipleInterfacesSuperclassesConcreteAndProxiedMappers() {
    ProxyFactory proxyFactory = new ProxyFactory(new PrimaryMapper());
    proxyFactory.addAdvice((MethodInterceptor) invocation -> invocation.proceed());
    @SuppressWarnings("unchecked")
    Mapper<? extends Source, ?> proxiedPrimaryMapper =
        (Mapper<? extends Source, ?>) proxyFactory.getProxy();

    SpringMapperLocator locator = new SpringMapperLocator(List.of(
        proxiedPrimaryMapper,
        new BaseSourceMapper(),
        new ConcreteSourceMapper()));

    assertEquals("primary:abc", locator.map(new MultiInterfaceContext("abc")));
    assertEquals("primary:abc", locator.map(new MultiInterfaceContext("abc"), String.class));
    assertEquals("base:xyz", locator.map(new DerivedSource("xyz")));
    assertEquals(14, locator.<Integer>map(new ConcreteOnlySource(7)));
    assertEquals(14, locator.map(new ConcreteOnlySource(7), Integer.class));
  }

  @Test
  void disambiguatesMultipleTargetsByExplicitTargetType() {
    SpringMapperLocator locator = new SpringMapperLocator(List.of(
        new ConcreteSourceMapper(),
        new ConcreteSourceToStringMapper()));

    ConcreteOnlySource source = new ConcreteOnlySource(5);
    assertThrows(IllegalStateException.class, () -> locator.map(source));
    assertEquals(10, locator.map(source, Integer.class));
    assertEquals("num=5", locator.map(source, String.class));
  }

  @Test
  void rejectsDuplicatesNullsAndMissingMappers() {
    assertThrows(
        IllegalStateException.class,
        () -> new SpringMapperLocator(List.of(new PrimaryMapper(), new PrimaryMapper())));

    SpringMapperLocator locator = new SpringMapperLocator(List.of(new PrimaryMapper()));
    assertThrows(IllegalArgumentException.class, () -> locator.map(null));
    assertThrows(IllegalArgumentException.class, () -> locator.map(null, String.class));
    assertThrows(
        IllegalArgumentException.class,
        () -> locator.map(new ConcreteOnlySource(1), null));
    assertThrows(
        IllegalArgumentException.class,
        () -> locator.map(new ConcreteOnlySource(1)));
    assertThrows(
        IllegalArgumentException.class,
        () -> locator.map(new MultiInterfaceContext("x"), Integer.class));
  }
}
