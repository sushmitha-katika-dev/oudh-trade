package com.oudhtrade.admin.service;

import com.oudhtrade.admin.dto.response.ImpactResponse;
import com.oudhtrade.admin.dto.response.SendResponse;

public interface ChangeService {
    ImpactResponse preview();
    SendResponse send();
}
