package com.example.prettypath;

@SuppressWarnings("unused")
public class Product {

	private String name;

	@SuppressWarnings("unused")
	public Product() {
		this("");
	}

	public Product(String name) {
		this.name = name;
	}

	public String getName() {
		return name;
	}

	@SuppressWarnings("unused")
	public void setName(String name) {
		this.name = name;
	}
}



