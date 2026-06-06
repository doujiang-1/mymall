package org.koko.mymalldemo1.service.impl;

import org.koko.mymalldemo1.EsProductRepository.ReadHistroyRepository;
import org.koko.mymalldemo1.model.ReadHistroy;
import org.koko.mymalldemo1.service.ReadHistroyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
public class ReadHistroyServiceImpl implements ReadHistroyService {
    @Autowired
    private ReadHistroyRepository readHistroyRepository;

    @Override
    public int add(ReadHistroy readHistroy) {
        readHistroy.setId( null);
        readHistroy.setCreateTime(new Date());
        readHistroyRepository.save(readHistroy);
        return 1;
    }

    @Override
    public int delete(List<String> ids) {
        List<ReadHistroy> deletelist=new ArrayList<>();
        for (String id:ids) {
            ReadHistroy readHistroy=new ReadHistroy();
            readHistroy.setId(id);
            deletelist.add(readHistroy);
        }
        readHistroyRepository.deleteAll(deletelist);
        return ids.size();
    }

    @Override
    public List<ReadHistroy> list(Long userId) {
        return readHistroyRepository.findByUserIdOrderByCreateTimeDesc(userId);
    }
}
