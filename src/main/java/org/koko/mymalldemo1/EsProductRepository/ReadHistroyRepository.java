package org.koko.mymalldemo1.EsProductRepository;

import org.koko.mymalldemo1.model.ReadHistroy;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface ReadHistroyRepository extends MongoRepository<ReadHistroy, String> {
    List<ReadHistroy> findByUserIdOrderByCreateTimeDesc(Long userId);
}
