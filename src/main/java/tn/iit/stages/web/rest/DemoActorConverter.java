package tn.iit.stages.web.rest;

import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;
import tn.iit.stages.service.TrackingActor;

@Component
public class DemoActorConverter implements Converter<String, TrackingActor> {

	@Override
	public TrackingActor convert(String value) {
		if (!value.matches("(STUDENT|TEACHER):[1-9][0-9]*")) {
			throw new IllegalArgumentException("Profil de démonstration invalide.");
		}
		String[] parts = value.split(":");
		return new TrackingActor(TrackingActor.Role.valueOf(parts[0]), Long.valueOf(parts[1]));
	}
}
