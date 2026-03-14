package com.classicsage.controller;

import com.classicsage.common.enums.BookCode;
import com.classicsage.common.exception.BizException;
import com.classicsage.common.result.Result;
import com.classicsage.common.result.ResultCode;
import com.classicsage.dto.request.KgqaRequest;
import com.classicsage.dto.response.GraphData;
import com.classicsage.dto.response.KgqaResponse;
import com.classicsage.entity.Person;
import com.classicsage.service.KgqaService;
import com.classicsage.service.PersonService;
import com.classicsage.service.RelationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 四大名著通用控制器
 *
 * <p>统一为四部书提供 RESTful API：
 * <pre>
 *   GET  /api/{book}/person                  人物列表
 *   GET  /api/{book}/person/{name}           人物详情
 *   GET  /api/{book}/person/search?keyword   模糊搜索
 *   GET  /api/{book}/person/{name}/profile   人物简介 HTML
 *   GET  /api/{book}/relation/all            全部关系图
 *   POST /api/{book}/kgqa                    智能问答
 *   GET  /api/{book}/eyeboom                 关系类型词云数据
 * </pre>
 *
 * <p>{book} = hong / shui / san / xi
 *
 * @author classicsage
 */
@RestController
@RequestMapping("/api/{book}")
@RequiredArgsConstructor
public class ClassicBookController {

    private final PersonService personService;
    private final RelationService relationService;
    private final KgqaService kgqaService;

    @GetMapping("/person")
    public Result<List<Person>> listPersons(@PathVariable("book") String book) {
        return Result.success(personService.listByBook(resolveBookCode(book)));
    }

    @GetMapping("/person/{name}")
    public Result<Person> personDetail(@PathVariable("book") String book, @PathVariable("name") String name) {
        Person person = personService.getDetail(resolveBookCode(book), name);
        if (person == null) {
            return Result.fail(ResultCode.NOT_FOUND.getCode(), "未找到人物: " + name);
        }
        return Result.success(person);
    }

    @GetMapping("/person/{name}/profile")
    public Result<String> personProfile(@PathVariable("book") String book, @PathVariable("name") String name) {
        return Result.success(personService.getProfileHtml(resolveBookCode(book), name));
    }

    @GetMapping("/person/search")
    public Result<List<Person>> searchPerson(@PathVariable("book") String book,
                                             @RequestParam(value = "keyword", required = false) String keyword) {
        return Result.success(personService.searchByName(resolveBookCode(book), keyword));
    }

    @GetMapping("/person/{name}/related")
    public Result<GraphData> relatedGraph(@PathVariable("book") String book, @PathVariable("name") String name) {
        return Result.success(personService.getRelatedGraph(resolveBookCode(book), name));
    }

    @GetMapping("/relation/all")
    public Result<GraphData> fullGraph(@PathVariable("book") String book) {
        return Result.success(relationService.getFullGraph(resolveBookCode(book)));
    }

    @PostMapping("/kgqa")
    public Result<KgqaResponse> kgqa(@PathVariable("book") String book,
                                     @RequestBody @Valid KgqaRequest req) {
        return Result.success(kgqaService.answer(req.getQuestion(), resolveBookCode(book), null));
    }

    @GetMapping("/eyeboom")
    public Result<List<Map<String, Object>>> eyeboom(@PathVariable("book") String book) {
        return Result.success(relationService.countByRelationType(resolveBookCode(book)));
    }

    /**
     * 把 URL 路径段转换为 BookCode（hong → HONG, shui → SHUI 等）
     */
    private String resolveBookCode(String book) {
        BookCode code = BookCode.ofPath(book);
        if (code == null || !code.isClassic()) {
            throw new BizException(ResultCode.PARAM_INVALID, "未知的书籍标识: " + book);
        }
        return code.getCode();
    }
}
