package fun.cyhgraph.service;

import fun.cyhgraph.dto.H5AuthDTO;
import fun.cyhgraph.vo.H5LoginVO;

public interface H5AuthService {

    H5LoginVO register(H5AuthDTO authDTO);

    H5LoginVO login(H5AuthDTO authDTO);
}
