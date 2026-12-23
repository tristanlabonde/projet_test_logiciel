package com.test_logiciel.services.impl;

import com.test_logiciel.models.ConnectionTimePolicy;
import java.time.Duration;

public class DefaultConnectionTimePolicy implements ConnectionTimePolicy {
    @Override
    public Duration getMinimumConnectionTime(String city) {
        throw new UnsupportedOperationException("Not implemented");
    }
}
