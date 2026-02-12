package com.classicsage.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * RAG 检索命中
 *
 * @author classicsage
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RagSearchHit implements Serializable {
    private Integer rank;
    private Integer chunkIndex;
    private String text;
    private Double score;
}
