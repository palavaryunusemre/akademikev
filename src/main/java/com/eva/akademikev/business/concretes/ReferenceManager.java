package com.eva.akademikev.business.concretes;

import com.eva.akademikev.business.abstracts.ReferenceService;
import com.eva.akademikev.dataAccess.abstracts.ReferenceCodeDao;
import com.eva.akademikev.entities.concretes.ReferenceCode;
import com.eva.akademikev.types.dtos.output.GetReferenceOutput;
import com.eva.akademikev.types.request.DeleteReferenceRequest;
import com.eva.akademikev.types.request.ReferenceRequest;
import com.eva.akademikev.types.request.UpdateReferenceRequest;
import com.eva.akademikev.utilities.result.DataResult;
import com.eva.akademikev.utilities.result.Result;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class ReferenceManager implements ReferenceService {
    private final ReferenceCodeDao referenceCodeDao;

    @Transactional
    @Override
    public Result<String> create(ReferenceRequest request) {
        ReferenceCode select = referenceCodeDao.findByCompanyName(request.getCompanyName().trim());
        if (select != null) {
            if (!select.isStatus()) {
                referenceCodeDao.update(select.getId(), request.getCompanyName().trim(), request.getCode().trim());
                return new Result<>(true, 200, "Referans kodu oluşturuldu.");
            }
            return new Result<>(false, 5005, String.format("%s şirketi için daha önceden referans kodu oluşturulmuştur.", request.getCompanyName().trim()));
        }
        ReferenceCode referenceCode = ReferenceCode.builder()
                .companyName(request.getCompanyName().trim())
                .code(request.getCode().trim())
                .status(true)
                .build();
        referenceCodeDao.save(referenceCode);
        return new Result<>(true, 200, "Referans kodu oluşturuldu.");
    }

    @Override
    public DataResult<List<GetReferenceOutput>> get() {
        return new DataResult<>(referenceCodeDao.get(), true, 200);
    }

    @Override
    @Transactional
    public Result<String> update(UpdateReferenceRequest request) {
        if (referenceCodeDao.update(request.getId(), request.getCompanyName().trim(), request.getCode().trim()) == 0) {
            return new Result<>(false, 5005, "Güncelleme esnasında bir hata oluştu.");
        }
        return new Result<>(true, 200, "Güncelleme başarılı.");
    }

    @Override
    @Transactional
    public Result<String> delete(DeleteReferenceRequest request) {
        if (referenceCodeDao.updateStatus(request.getId()) == 0)
            return new Result<>(false, 5005, "Silme işlemi sırasında bir hata oluştu.");
        return new Result<>(true, 200, "Silme işlemi başarılı.");
    }
}
