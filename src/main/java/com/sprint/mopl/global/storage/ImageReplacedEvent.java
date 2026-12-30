package com.sprint.mopl.global.storage;

/* 이미지가 바뀌었을 때 발행한다. 트랜잭션 안에서 발행해야 이전 파일이 지워진다. */
public record ImageReplacedEvent(String oldImageUrl) {}
