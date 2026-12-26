package com.sporty.feeds.mapper;

import com.sporty.feeds.domain.FeedMessage;

/**
 * Converts one provider's request into the standard message.
 *
 * @param <T> the provider's request type
 */
public interface FeedMapper<T> {

    FeedMessage toStandardMessage(T request);
}
