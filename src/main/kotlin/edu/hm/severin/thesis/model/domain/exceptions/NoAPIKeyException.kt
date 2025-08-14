package edu.hm.severin.thesis.model.domain.exceptions

class NoAPIKeyException:Exception("The loaded API-key was null: Double check if the defined API-key is expired and make sure it has the ADMIN role")