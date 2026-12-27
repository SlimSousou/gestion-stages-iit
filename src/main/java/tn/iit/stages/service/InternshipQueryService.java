package tn.iit.stages.service;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.stages.dto.InternshipResponse;

@Service
@Transactional(readOnly = true)
public class InternshipQueryService {

	private final TrackingService tracking;

	public InternshipQueryService(TrackingService tracking) {
		this.tracking = tracking;
	}

	public InternshipResponse current(TrackingActor actor, Long id, String year) {
		return InternshipResponse.from(tracking.current(actor, id, year));
	}

	public List<InternshipResponse> supervised(TrackingActor actor, Long id) {
		return tracking.supervised(actor, id).stream().map(InternshipResponse::from).toList();
	}

	public InternshipResponse detail(TrackingActor actor, Long id) {
		return InternshipResponse.from(tracking.detail(actor, id));
	}
}
