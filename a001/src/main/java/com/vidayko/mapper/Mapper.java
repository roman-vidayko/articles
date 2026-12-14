/*
 * Copyright (c) 2025 Roman Vidayko
 * www.linkedin.com/in/roman-vidayko
 */

package com.vidayko.mapper;

/**
 * Maps a {@link Source} instance to a target object of type {@code T}.
 *
 * @param <S> source type
 * @param <T> target type
 */
public interface Mapper<S extends Source, T> {

  T map(S source);
}
