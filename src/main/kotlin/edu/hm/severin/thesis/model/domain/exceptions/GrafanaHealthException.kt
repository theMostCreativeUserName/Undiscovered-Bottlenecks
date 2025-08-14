package edu.hm.severin.thesis.model.domain.exceptions

class GrafanaHealthException(boolean: Boolean):Exception("Grafana instance [isProd:$boolean] is not healthy")