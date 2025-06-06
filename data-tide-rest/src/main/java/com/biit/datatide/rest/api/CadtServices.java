package com.biit.datatide.rest.api;

import com.biit.datatide.core.controllers.CadtController;
import com.biit.datatide.core.controllers.FormController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/cadt")
public class CadtServices extends FormServices {

    private final CadtController cadtController;

    public CadtServices(CadtController cadtController) {
        this.cadtController = cadtController;
    }

    @Override
    protected FormController getFormController() {
        return cadtController;
    }
}
