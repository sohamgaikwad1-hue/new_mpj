package com.campus.servlet;

import com.campus.model.Facility;
import com.campus.service.NavigationService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class NavigationServlet extends HttpServlet {
    private final NavigationService navigationService = new NavigationService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        try {
            List<Facility> facilities = navigationService.searchFacilities(
                    request.getParameter("keyword"),
                    request.getParameter("type"),
                    request.getParameter("building"),
                    request.getParameter("floor")
            );
            List<Facility> allFacilities = navigationService.allFacilities();
            Map<Integer, String> shortestRoutes = new HashMap<>();
            String sourceRoom = request.getParameter("sourceRoom");
            if (sourceRoom != null && !sourceRoom.isBlank()) {
                int sourceId = Integer.parseInt(sourceRoom);
                Facility sourceFacility = navigationService.findFacilityById(sourceId);
                if (sourceFacility != null) {
                    for (Facility target : facilities) {
                        shortestRoutes.put(
                                target.getFacilityId(),
                                navigationService.shortestPathText(sourceFacility, target, allFacilities)
                        );
                    }
                    request.setAttribute("sourceFacility", sourceFacility);
                }
            }
            request.setAttribute("facilities", facilities);
            request.setAttribute("allFacilities", allFacilities);
            request.setAttribute("shortestRoutes", shortestRoutes);
            request.setAttribute("navigationService", navigationService);
            request.getRequestDispatcher("/navigation.jsp").forward(request, response);
        } catch (Exception e) {
            throw new ServletException("Facility search failed", e);
        }
    }
}
