package org.example.aispingboot.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.example.aispingboot.DTO.response.ConsultationSessionVO;
import org.example.aispingboot.entity.ConsultationSession;

@Mapper
public interface ConsultationSessionMapper extends BaseMapper<ConsultationSession> {

    IPage<ConsultationSessionVO> selectSessionPage(IPage<ConsultationSessionVO> page,
                                                   @Param("userId") Long userId);
}
