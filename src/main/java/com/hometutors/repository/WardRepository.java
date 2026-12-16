package com.hometutors.repository;

import com.hometutors.domain.Ward;

import java.util.List;

public interface WardRepository extends CrudRepository<Ward> {

    List<Ward> findByClientId(long clientId);
}
