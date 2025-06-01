package com.eva.akademikev.business.abstracts;

import com.eva.akademikev.enums.ClassType;
import com.eva.akademikev.enums.MeetingType;
import com.eva.akademikev.types.dtos.output.AcademicTrackTypeOutput;
import com.eva.akademikev.utilities.result.DataResult;

import java.util.List;

public interface EnumService {
    DataResult<MeetingType[]> getMeetingType();
    DataResult<ClassType[]> getClassType();
    DataResult<List<AcademicTrackTypeOutput>> getAcademicTrackType();
}
