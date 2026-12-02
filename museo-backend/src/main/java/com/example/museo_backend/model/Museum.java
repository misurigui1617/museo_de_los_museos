package com.example.museo_backend.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;

@Entity
@Table(name = "museums")
public class Museum {

	@Id
	@Column(name = "id", nullable = false, unique = true)
	private String id;

	@NotBlank
	@Column(nullable = false)
	private String name;

	private String country;
	private String city;

	@Column(length = 4000)
	private String description;

	private String classification;
	private String virtualTourUrl;
	private String imageUrl;

	@Column(length = 1000)
	private String imagePath;

	private Integer imageResId;
	private double latitude;
	private double longitude;
	private boolean isFavorite;

	public Museum() {
	}

	public Museum(String id, String name, String country, String city, String description,
			String classification, String virtualTourUrl, String imageUrl, int imageResId,
			double latitude, double longitude, boolean isFavorite) {
		this.id = id;
		this.name = name;
		this.country = country;
		this.city = city;
		this.description = description;
		this.classification = classification;
		this.virtualTourUrl = virtualTourUrl;
		this.imageUrl = imageUrl;
		this.imageResId = imageResId;
		this.latitude = latitude;
		this.longitude = longitude;
		this.isFavorite = isFavorite;
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getCountry() {
		return country;
	}

	public void setCountry(String country) {
		this.country = country;
	}

	public String getCity() {
		return city;
	}

	public void setCity(String city) {
		this.city = city;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public String getClassification() {
		return classification;
	}

	public void setClassification(String classification) {
		this.classification = classification;
	}

	public String getVirtualTourUrl() {
		return virtualTourUrl;
	}

	public void setVirtualTourUrl(String virtualTourUrl) {
		this.virtualTourUrl = virtualTourUrl;
	}

	public String getImageUrl() {
		return imageUrl;
	}

	public void setImageUrl(String imageUrl) {
		this.imageUrl = imageUrl;
	}

	public Integer getImageResId() {
		return imageResId;
	}

	public void setImageResId(Integer imageResId) {
		this.imageResId = imageResId;
	}

	public String getImagePath() {
		return imagePath;
	}

	public void setImagePath(String imagePath) {
		this.imagePath = imagePath;
	}

	public double getLatitude() {
		return latitude;
	}

	public void setLatitude(double latitude) {
		this.latitude = latitude;
	}

	public double getLongitude() {
		return longitude;
	}

	public void setLongitude(double longitude) {
		this.longitude = longitude;
	}

	public boolean getIsFavorite() {
		return isFavorite;
	}

	public void setIsFavorite(boolean isFavorite) {
		this.isFavorite = isFavorite;
	}
}
