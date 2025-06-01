package com.eva.akademikev.business.concretes;

import com.eva.akademikev.business.abstracts.EnumService;
import com.eva.akademikev.enums.AcademicTrackTypeEnum;
import com.eva.akademikev.enums.ClassType;
import com.eva.akademikev.enums.MeetingType;
import com.eva.akademikev.types.dtos.output.AcademicTrackTypeOutput;
import com.eva.akademikev.utilities.result.DataResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class EnumManager implements EnumService {
    @Override
    public DataResult<MeetingType[]> getMeetingType() {
        return new DataResult<>(MeetingType.values(),true,200);
    }
    @Override
    public DataResult<ClassType[]> getClassType() {
        return new DataResult<>(ClassType.values(),true,200);
    }
    @Override
    public DataResult<List<AcademicTrackTypeOutput>> getAcademicTrackType() {
        List<AcademicTrackTypeOutput> outputs = Arrays.stream(AcademicTrackTypeEnum.values()).map(type-> new AcademicTrackTypeOutput(type.name(),type.getValue())).collect(Collectors.toList());
        return new DataResult<>(outputs,true,200);
    }

}
