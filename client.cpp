#include<WinSock2.h> 
#include<iostream>
#pragma comment(lib, "ws2_32.lib")
#include "opencv2/opencv.hpp"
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
	
	SOCKET sockCli = socket(AF_INET, SOCK_DGRAM,0);
	SOCKADDR_IN addrSrv;
	addrSrv.sin_addr.S_un.S_addr = inet_addr("127.0.0.1");
	addrSrv.sin_family = AF_INET;
	addrSrv.sin_port = htons(6001);

	SOCKADDR_IN addrCli;
	int len = sizeof(SOCKADDR);
	
	char sendBuf[]="hello server \n";
	char recvBuf[1000];
	byte *data;
	int char_length=0;
	
//	std::cout <<"ver" << sendBuf<<std::endl;
//	
//	sendto(sockCli, sendBuf, strlen(sendBuf)+1,0,(SOCKADDR *)&addrSrv,len);
	recvfrom(sockCli,recvBuf,100,0,(SOCKADDR *)&addrCli,&len);
	std::cout << "recv from: " << recvBuf << std::endl;
	char_length = strlen(recvBuf); 
	data = (BYTE*)recvBuf;
	
//	cv::Mat imageWithData = cv::Mat(char_length, 1, CV_8U, data).clone();
//	cv::Mat reshapedImage = imageWithData.reshape(0, numberOfRows);
	
	closesocket(sockCli);
	WSACleanup();
	
	system("pause");
	return 0;
}
