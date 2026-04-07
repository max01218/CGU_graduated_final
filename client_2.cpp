#include<WinSock2.h> 
#include<iostream>
#pragma comment(lib, "ws2_32.lib")
#include <stdio.h>  
#include <stdlib.h>  
#include <windows.h>  
//#include "opencv2/opencv.hpp"
//typedef struct  
//    {  
//        BYTE b;  
//        BYTE g;  
//        BYTE r;  
//    }RGB;  
//      
//void imgOpr(RGB &a,RGB &b)  
//    {  
//        b.b=a.b;      
//        b.g=a.g;  
//        b.r=a.r;  
//    }  
//      
int main(void){
	WORD wVersion;
	WSADATA wsaData;
	int err;
	
	wVersion = MAKEWORD(1,1);
	err = WSAStartup(wVersion, &wsaData);
	if(err != 0 ){
		return err;
	}
	
	if(LOBYTE(wsaData.wVersion)!=1||HIBYTE(wsaData.wVersion)!=1){
		WSACleanup();
		return -1;
	}
	
	SOCKET sockSrv = socket(AF_INET, SOCK_DGRAM,0);
	
	SOCKADDR_IN addrSrv;
	addrSrv.sin_addr.S_un.S_addr = htonl(INADDR_ANY);
	addrSrv.sin_family = AF_INET;
	addrSrv.sin_port = htons(6001);
	
	bind(sockSrv, (SOCKADDR *)&addrSrv, sizeof(SOCKADDR));
	
	SOCKADDR_IN addrCli;
	int len = sizeof(SOCKADDR);
	
	char sendBuf[]="hello Client \n";
	char recvBuf[4096];
	byte *data;
	int char_length=0;
	
	std::cout <<"start UDP server with port 6001" << std::endl;
	while(1){
		recvfrom(sockSrv, recvBuf, 4096, 0, (SOCKADDR *)&addrCli, &len);
		std::cout<< "Recv:" << recvBuf  << std::endl;
		char_length = strlen(recvBuf); 
		data = (BYTE*)recvBuf;
//		cv::Mat imageWithData = cv::Mat(char_length, 1, CV_8U, data).clone();
//		cv::Mat reshapedImage = imageWithData.reshape(0, numberOfRows);
//		sendto(sockSrv, sendBuf, strlen(sendBuf)+1,0,(SOCKADDR *)&addrCli, len);
//		std::cout << "Send:"<< sendBuf << std::endl;
	}
	
	closesocket(sockSrv);
	WSACleanup();
	
	return 0;
}
