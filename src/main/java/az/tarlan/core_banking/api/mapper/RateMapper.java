package az.tarlan.core_banking.api.mapper;

import az.tarlan.core_banking.api.dto.RateDto;
import az.tarlan.core_banking.model.Rate;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class RateMapper {

    public RateDto toDto(Rate rate) {
        if (rate == null) {
            return null;
        }
        RateDto dto = new RateDto();
        dto.setId(rate.getId());
        dto.setFromCcy(rate.getFromCcy());
        dto.setToCcy(rate.getToCcy());
        dto.setRate(rate.getRate());
        dto.setDate(rate.getDate());
        return dto;
    }

    public Rate toEntity(RateDto dto) {
        if (dto == null) {
            return null;
        }
        Rate rate = new Rate();
        rate.setId(dto.getId());
        rate.setFromCcy(dto.getFromCcy());
        rate.setToCcy(dto.getToCcy());
        rate.setRate(dto.getRate());
        rate.setDate(dto.getDate());
        return rate;
    }

    public List<RateDto> toDtoList(List<Rate> rates) {
        if (rates == null) {
            return null;
        }
        return rates.stream().map(this::toDto).collect(Collectors.toList());
    }

    public List<Rate> toEntityList(List<RateDto> dtos) {
        if (dtos == null) {
            return null;
        }
        return dtos.stream().map(this::toEntity).collect(Collectors.toList());
    }
}
