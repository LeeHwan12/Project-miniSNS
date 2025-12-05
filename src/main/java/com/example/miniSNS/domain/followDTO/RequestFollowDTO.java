package com.example.miniSNS.domain.followDTO;

import com.example.miniSNS.entity.Following;
import com.example.miniSNS.entity.Users;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RequestFollowDTO {

   private Long followingId;

   public Following toEntity(Users follower, Users following) {
       return Following.builder()
               .follower(follower)
               .following(following)
               .build();
   }
}
