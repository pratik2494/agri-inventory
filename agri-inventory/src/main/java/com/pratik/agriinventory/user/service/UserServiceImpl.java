//package com.pratik.agriinventory.user.service;
//
//import com.pratik.agriinventory.user.dto.RegisterUserRequest;
//import com.pratik.agriinventory.user.entity.AppUser;
//
//public class UserServiceImpl {
//
//	@Override
//	public AppUser register(RegisterUserRequest request) {
//
//	    if (appUserRepository.findByMobile(request.getMobile()).isPresent()) {
//	        throw new RuntimeException("Mobile number already exists");
//	    }
//
//	    AppUser user = new AppUser();
//
//	    user.setName(request.getName());
//	    user.setMobile(request.getMobile());
//	    user.setEmail(request.getEmail());
//	    user.setCity(request.getCity());
//
//	    return appUserRepository.save(user);
//	}
//}
