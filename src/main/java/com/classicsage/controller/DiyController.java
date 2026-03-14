package com.classicsage.controller;

import com.classicsage.common.exception.BizException;
import com.classicsage.common.result.Result;
import com.classicsage.common.result.ResultCode;
import com.classicsage.dto.request.DiySearchRequest;
import com.classicsage.dto.request.KgqaRequest;
import com.classicsage.dto.response.GraphData;
import com.classicsage.dto.response.KgqaResponse;
import com.classicsage.entity.DiyBook;
import com.classicsage.entity.Person;
import com.classicsage.service.DiyBookService;
import com.classicsage.service.KgqaService;
import com.classicsage.service.PersonService;
import com.classicsage.service.RelationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * 图谱 DIY 控制器
 *
 * <p>对应原 Python 系统的 T* + Z* 路由群：
 * <pre>
 *   POST /api/diy/upload                    上传 TXT 自动抽取
 *   POST /api/diy/search                    输入书名生成
 *   GET  /api/diy/check?bookName=xxx        检查是否已生成过
 *   GET  /api/diy/{uuid}                    DIY 元数据
 *   GET  /api/diy/{uuid}/graph              图谱数据
 *   GET  /api/diy/{uuid}/person             人物列表
 *   GET  /api/diy/{uuid}/person/search      搜索人物
 *   POST /api/diy/{uuid}/kgqa               问答
 * </pre>
 *
 * @author classicsage
 */
@Slf4j
@RestController
@RequestMapping("/api/diy")
@RequiredArgsConstructor
public class DiyController {

    private final DiyBookService diyBookService;
    private final RelationService relationService;
    private final PersonService personService;
    private final KgqaService kgqaService;

    @PostMapping("/upload")
    public Result<DiyBook> upload(@RequestParam("file") MultipartFile file) throws IOException {
        if (file.isEmpty()) {
            throw new BizException(ResultCode.DIY_FILE_EMPTY);
        }
        String filename = file.getOriginalFilename();
        if (filename == null || !filename.toLowerCase().endsWith(".txt")) {
            throw new BizException(ResultCode.DIY_FILE_INVALID);
        }
        String text = new String(file.getBytes(), StandardCharsets.UTF_8);
        DiyBook diyBook = diyBookService.generateFromUpload(text, filename, null);
        return Result.success(diyBook);
    }

    @PostMapping("/search")
    public Result<DiyBook> searchByBookName(@RequestBody @Valid DiySearchRequest req) {
        DiyBook diyBook = diyBookService.generateFromBookName(req.getBookName(), null);
        return Result.success(diyBook);
    }

    @GetMapping("/check")
    public Result<Boolean> check(@RequestParam("bookName") String bookName) {
        return Result.success(diyBookService.checkExists(bookName));
    }

    @GetMapping("/{uuid}")
    public Result<DiyBook> detail(@PathVariable("uuid") String uuid) {
        DiyBook book = diyBookService.getByUuid(uuid);
        if (book == null) {
            return Result.fail(ResultCode.NOT_FOUND.getCode(), "DIY 图谱不存在: " + uuid);
        }
        return Result.success(book);
    }

    @GetMapping("/{uuid}/graph")
    public Result<GraphData> graph(@PathVariable("uuid") String uuid) {
        return Result.success(relationService.getDiyGraph(uuid));
    }

    @GetMapping("/{uuid}/person")
    public Result<List<Person>> persons(@PathVariable("uuid") String uuid) {
        return Result.success(personService.listByDiyUuid(uuid));
    }

    @PostMapping("/{uuid}/kgqa")
    public Result<KgqaResponse> kgqa(@PathVariable("uuid") String uuid,
                                     @RequestBody @Valid KgqaRequest req) {
        return Result.success(kgqaService.answer(req.getQuestion(), "DIY", uuid));
    }
}
