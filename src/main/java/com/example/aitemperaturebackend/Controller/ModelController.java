package com.example.aitemperaturebackend.Controller;

import com.example.aitemperaturebackend.Model.ModelRegistry;
import com.example.aitemperaturebackend.Service.ModelManagerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/weights")
public class ModelController {

    @Autowired
    private ModelManagerService modelManagerService;

    /**
     * GET /weights
     * 返回当前用户可用的所有权重（官方 + 用户导出）
     */
    @GetMapping
    public List<ModelRegistry> getWeights(@RequestHeader("X-User-ID") String userId) {
        return modelManagerService.getUserWeights(userId);
    }
}
