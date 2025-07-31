package com.biit.datatide.rest.api;


import com.biit.server.rest.SecurityService;
import com.biit.server.security.IUserOrganizationProvider;
import com.biit.server.security.model.IUserOrganization;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

import java.util.List;

@Primary
@Service("securityService")
public class DataTideSecurityService extends SecurityService {

    private static final String VIEWER = "DATATIDE_VIEWER";
    private static final String ADMIN = "DATATIDE_ADMIN";
    private static final String EDITOR = "DATATIDE_EDITOR";
    private static final String ORGANIZATION_ADMIN = "DATATIDE_ORGANIZATION_ADMIN";

    private String viewerPrivilege = null;
    private String adminPrivilege = null;
    private String editorPrivilege = null;
    private String orgAdminPrivilege = null;

    public DataTideSecurityService(List<IUserOrganizationProvider<? extends IUserOrganization>> userOrganizationProviders) {
        super(userOrganizationProviders);
    }

    @Override
    public String getViewerPrivilege() {
        if (viewerPrivilege == null) {
            viewerPrivilege = VIEWER.toUpperCase();
        }
        return viewerPrivilege;
    }

    @Override
    public String getAdminPrivilege() {
        if (adminPrivilege == null) {
            adminPrivilege = ADMIN.toUpperCase();
        }
        return adminPrivilege;
    }

    @Override
    public String getEditorPrivilege() {
        if (editorPrivilege == null) {
            editorPrivilege = EDITOR.toUpperCase();
        }
        return editorPrivilege;
    }

    @Override
    public String getOrganizationAdminPrivilege() {
        if (orgAdminPrivilege == null) {
            orgAdminPrivilege = ORGANIZATION_ADMIN.toUpperCase();
        }
        return orgAdminPrivilege;
    }
}
