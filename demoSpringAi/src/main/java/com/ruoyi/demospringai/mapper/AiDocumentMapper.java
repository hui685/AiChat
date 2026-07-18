package com.ruoyi.demospringai.mapper;

import com.ruoyi.demospringai.entity.AiDocument;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface AiDocumentMapper {

    int insertDocument(AiDocument document);

    List<AiDocument> selectAllDocuments();

    AiDocument selectDocumentById(@Param("id") Long id);

    int deleteDocument(@Param("id") Long id);
}