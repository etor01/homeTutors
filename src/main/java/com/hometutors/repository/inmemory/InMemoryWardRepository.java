package com.hometutors.repository.inmemory;

import com.hometutors.domain.Ward;
import com.hometutors.repository.WardRepository;

import java.util.List;

public final class InMemoryWardRepository extends InMemoryCrudRepository<Ward> implements WardRepository {

    @Override
    public List<Ward> findByClientId(long clientId) {
        return findWhere(ward -> ward.clientId() == clientId);
    }
}
