package com.biit.datatide.rest.api;

import com.biit.datatide.core.controllers.MyEntityController;
import com.biit.datatide.core.converters.MyEntityConverter;
import com.biit.datatide.core.converters.models.MyEntityConverterRequest;
import com.biit.datatide.core.providers.MyEntityProvider;
import com.biit.datatide.core.models.MyEntityDTO;
import com.biit.datatide.persistence.entities.MyEntity;
import com.biit.datatide.persistence.repositories.MyEntityRepository;
import com.biit.server.rest.ElementServices;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/entities")
public class MyEntityServices extends ElementServices<MyEntity, Long, MyEntityDTO, MyEntityRepository,
        MyEntityProvider, MyEntityConverterRequest, MyEntityConverter, MyEntityController> {

    public MyEntityServices(MyEntityController controller) {
        super(controller);
    }
}
