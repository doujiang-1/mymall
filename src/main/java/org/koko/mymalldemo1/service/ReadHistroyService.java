package org.koko.mymalldemo1.service;

import org.koko.mymalldemo1.model.ReadHistroy;

import java.util.List;

public interface ReadHistroyService {
    int add(ReadHistroy readHistroy);

    int delete(List<String> ids);

    List<ReadHistroy> list(Long userId);
}
