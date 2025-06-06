package com.biit.datatide.rest.api;

import com.biit.datatide.core.controllers.FormController;
import com.biit.datatide.core.controllers.NcaController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/nca")
public class NcaServices extends FormServices {

    private final NcaController ncaController;

    public NcaServices(NcaController ncaController) {
        this.ncaController = ncaController;
    }

    @Override
    protected FormController getFormController() {
        return ncaController;
    }
}
