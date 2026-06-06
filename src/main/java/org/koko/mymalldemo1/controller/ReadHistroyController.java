package org.koko.mymalldemo1.controller;

import io.swagger.annotations.Api;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import org.koko.mymalldemo1.model.ReadHistroy;
import org.koko.mymalldemo1.model.Result;
import org.koko.mymalldemo1.service.ReadHistroyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@Api(tags = "用户浏览记录")
@RequestMapping("/readHistroy")
public class ReadHistroyController {
    @Autowired
    private ReadHistroyService readHistroyService;

    @PostMapping("/add")
    public Result<Integer> add(@RequestBody ReadHistroy readHistroy) {
        int count = readHistroyService.add(readHistroy);
        return Result.success(count);
    }

    @DeleteMapping("/delete")
    public Result<Integer> delete(@RequestParam("ids") List<String> ids) {
        int count = readHistroyService.delete(ids);
        return  Result.success(count);
    }

    @GetMapping("/list")
    public Result<List<ReadHistroy>> list(Long userId){
        List<ReadHistroy> list = readHistroyService.list(userId);
        return  Result.success(list);
    }



}
