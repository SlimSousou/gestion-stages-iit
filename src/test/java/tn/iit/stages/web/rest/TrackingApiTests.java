package tn.iit.stages.web.rest;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.stages.TrackingFixture;
import tn.iit.stages.service.TrackingActor;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class TrackingApiTests extends TrackingFixture {

	@Autowired MockMvc mvc;

	private String root() {
		return "/api/v1/internships/" + id;
	}

	private String profile(TrackingActor actor) {
		return actor.role() + ":" + actor.id();
	}

	private ResultActions send(TrackingActor actor, String path, String json) throws Exception {
		return mvc.perform(post(root() + path).header("X-Demo-Actor", profile(actor))
				.contentType("application/json").content(json));
	}

	private void start() throws Exception {
		mvc.perform(patch(root()).header("X-Demo-Actor", profile(teacher))
				.contentType("application/json").content("{\"status\":\"IN_PROGRESS\"}"))
				.andExpect(status().isNoContent());
	}

	@Test
	void scopedDetails() throws Exception {
		mvc.perform(get("/api/v1/students/{id}/internship", student.id()).param("academicYear", "2026-2027")
				.header("X-Demo-Actor", profile(student)))
				.andExpect(status().isOk()).andExpect(jsonPath("$.company.name").value("Demo"));
		mvc.perform(get("/api/v1/teachers/{id}/internships", teacher.id()).header("X-Demo-Actor", profile(teacher)))
				.andExpect(jsonPath("$[0].student.id").value(student.id()));
		mvc.perform(get(root()).header("X-Demo-Actor", "TEACHER:999999")).andExpect(status().isForbidden());
		mvc.perform(get(root())).andExpect(status().isBadRequest());
		mvc.perform(get("/api/v1/internships/-1").header("X-Demo-Actor", profile(student)))
				.andExpect(status().isNotFound()).andExpect(jsonPath("$.status").value(404));
	}

	@Test
	void historiesHaveReadableLocations() throws Exception {
		start();
		for (String[] sample : new String[][] {
				{"/progress-updates", "{\"description\":\"Test\",\"progressPercentage\":25}"},
				{"/deliverables", "{\"title\":\"Code\",\"url\":\"https://example.org\"}"},
				{"/meetings", "{\"agenda\":\"Point\",\"scheduledAt\":\"2027-04-02T09:00:00Z\"}"},
				{"/observations", "{\"type\":\"OBSERVATION\",\"content\":\"Bravo\"}"}
		}) {
			boolean isStudent = sample[0].matches("/(progress-updates|deliverables)");
			String location = send(isStudent ? student : teacher, sample[0], sample[1])
					.andExpect(status().isCreated()).andExpect(header().exists("Location"))
					.andReturn().getResponse().getHeader("Location");
			mvc.perform(get(location).header("X-Demo-Actor", profile(isStudent ? teacher : student)))
					.andExpect(status().isOk()).andExpect(jsonPath("$.id").isNumber());
		}
	}

	@Test
	void rejectsFractionalProgressBeforeRounding() throws Exception {
		start();
		send(student, "/progress-updates", "{\"description\":\"Test\",\"progressPercentage\":100.9}")
				.andExpect(status().isBadRequest()).andExpect(jsonPath("$.status").value(400));
		mvc.perform(get(root() + "/progress-updates").header("X-Demo-Actor", profile(student)))
				.andExpect(jsonPath("$").isEmpty());
	}

	@Test
	void rejectsNumericStatuses() throws Exception {
		mvc.perform(patch(root()).header("X-Demo-Actor", profile(teacher))
				.contentType("application/json").content("{\"status\":1}"))
				.andExpect(status().isBadRequest()).andExpect(jsonPath("$.status").value(400));
		mvc.perform(get(root()).header("X-Demo-Actor", profile(student)))
				.andExpect(jsonPath("$.status").value("PLANNED"));
	}

	@Test
	void errorsAndTransitions() throws Exception {
		send(student, "/progress-updates", "{\"description\":\"Test\"}").andExpect(status().isConflict());
		start();
		send(student, "/observations", "{\"type\":\"OBSERVATION\",\"content\":\"Test\"}").andExpect(status().isForbidden());
		send(student, "/progress-updates", "{\"description\":\"Test\",\"progressPercentage\":-1}")
				.andExpect(status().isBadRequest()).andExpect(jsonPath("$.detail").exists());
		send(student, "/deliverables", "{\"title\":\"X\",\"url\":\"file:///tmp\"}").andExpect(status().isBadRequest());
		send(teacher, "/meetings", "{").andExpect(status().isBadRequest());
		String step = "/milestones/" + tracking.milestones(student, id).get(0).getId();
		send(student, step + "/submissions", "").andExpect(jsonPath("$.status").value("SUBMITTED"));
		send(teacher, step + "/reviews", "{\"decision\":\"REVISION_REQUIRED\"}").andExpect(status().isConflict());
		send(teacher, step + "/reviews", "{\"decision\":\"APPROVED\"}").andExpect(jsonPath("$.status").value("APPROVED"));
	}
}
